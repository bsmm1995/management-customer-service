package com.managementcustomerservice.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import liquibase.exception.LiquibaseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

@Tag("postgres")
class PostgresIntegrationTest {
    private static final UUID ACTOR = UUID.randomUUID();
    @BeforeAll
    static void migrateDedicatedDatabase() throws LiquibaseException {
        PostgresTestDatabase.migrate();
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
        try (var connection = PostgresTestDatabase.connect();
             var statement = connection.prepareStatement("select next_ticket('QA',current_date)");
             var result = statement.executeQuery()) {
            result.next();
            return result.getString(1);
        }
    }

    @Test
    void auditTrailSurvivesLogicalDeletion() throws SQLException {
        try (var connection = PostgresTestDatabase.connect()) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                statement.execute("set local app.actor='" + ACTOR + "'");
                statement.execute("set local app.ip='127.0.0.1'");
                statement.execute("insert into registers(name) values ('TEST-AUDIT')");
                statement.execute("update registers set deleted_at=now() where name='TEST-AUDIT'");
                try (var result = statement.executeQuery("""
                        select created_by,deleted_by,host(deleted_ip) from registers where name='TEST-AUDIT'
                        """)) {
                    assertThat(result.next()).isTrue();
                    assertThat(result.getObject(1, UUID.class)).isEqualTo(ACTOR);
                    assertThat(result.getObject(2, UUID.class)).isEqualTo(ACTOR);
                    assertThat(result.getString(3)).isEqualTo("127.0.0.1");
                }
            } finally {
                connection.rollback();
            }
        }
    }

    @Test
    void menuRejectsUnknownRoles() throws SQLException {
        try (var connection = PostgresTestDatabase.connect(); var statement = connection.createStatement()) {
            assertThatThrownBy(() -> statement.execute("insert into menu(role,path,position) values ('CASHER','tickets',1)"))
                .isInstanceOf(SQLException.class).hasMessageContaining("menu_role_check");
        }
    }
}
