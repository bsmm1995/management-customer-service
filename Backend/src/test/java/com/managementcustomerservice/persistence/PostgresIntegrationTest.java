package com.managementcustomerservice.persistence;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("postgres")
class PostgresIntegrationTest {
    private static final String URL = System.getenv("TEST_DB_URL");
    private static final String USER = System.getenv("TEST_DB_USER");
    private static final String PASSWORD = System.getenv("TEST_DB_PASSWORD");

    @BeforeAll
    static void migrateDedicatedDatabase() {
        if (URL == null || !URL.matches("jdbc:postgresql://(localhost|127[.]0[.]0[.]1):[0-9]+/customer_service_test")) {
            throw new IllegalStateException("Set TEST_DB_URL to a dedicated local customer_service_test database");
        }
        Flyway.configure().dataSource(URL, USER, PASSWORD).load().migrate();
    }

    @Test
    void simultaneousRequestsGetDifferentNumbers() throws Exception {
        try (var workers = Executors.newFixedThreadPool(4)) {
            var results = IntStream.range(0, 8).mapToObj(i -> workers.submit(this::requestNumber)).toList();
            var numbers = new HashSet<String>();
            for (Future<String> value : results) numbers.add(value.get());
            assertThat(numbers).hasSize(8).allMatch(code -> code.matches("QA[0-9]{4}"));
        }
    }

    private String requestNumber() throws SQLException {
        try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
             var statement = connection.prepareStatement("select next_ticket('QA',current_date)");
             var result = statement.executeQuery()) {
            result.next();
            return result.getString(1);
        }
    }

    @Test
    void auditTrailSurvivesLogicalDeletion() throws SQLException {
        try (var connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                statement.execute("set local app.actor='123'");
                statement.execute("set local app.ip='127.0.0.1'");
                statement.execute("insert into registers(name) values ('TEST-AUDIT')");
                statement.execute("update registers set deleted_at=now() where name='TEST-AUDIT'");
                try (var result = statement.executeQuery("""
                        select created_by,deleted_by,host(deleted_ip) from registers where name='TEST-AUDIT'
                        """)) {
                    assertThat(result.next()).isTrue();
                    assertThat(result.getLong(1)).isEqualTo(123);
                    assertThat(result.getLong(2)).isEqualTo(123);
                    assertThat(result.getString(3)).isEqualTo("127.0.0.1");
                }
            } finally {
                connection.rollback();
            }
        }
    }
}
