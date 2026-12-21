package com.managementcustomerservice.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.flywaydb.core.Flyway;

final class PostgresTestDatabase {
    private static final String URL = System.getenv("TEST_DB_URL");
    private static final String USER = System.getenv("TEST_DB_USER");
    private static final String PASSWORD = System.getenv("TEST_DB_PASSWORD");

    private PostgresTestDatabase() {
    }

    static void migrate() {
        if (URL == null || !URL.matches("jdbc:postgresql://(localhost|127[.]0[.]0[.]1):[0-9]+/customer_service_test")) {
            throw new IllegalStateException("Set TEST_DB_URL to a dedicated local customer_service_test database");
        }
        Flyway.configure().dataSource(URL, USER, PASSWORD).load().migrate();
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static String[] applicationProperties() {
        return new String[] {"spring.datasource.url=" + URL, "spring.datasource.username=" + USER,
            "spring.datasource.password=" + PASSWORD};
    }
}
