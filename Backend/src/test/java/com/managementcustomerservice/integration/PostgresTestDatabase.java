package com.managementcustomerservice.integration;

import liquibase.command.CommandScope;
import liquibase.command.core.UpdateCommandStep;
import liquibase.command.core.helpers.DbUrlConnectionArgumentsCommandStep;
import liquibase.exception.LiquibaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

final class PostgresTestDatabase {
    private static final String CHANGELOG = "db/changelog/db.changelog-master.yaml";
    private static final String URL = System.getenv("TEST_DB_URL");
    private static final String USER = System.getenv("TEST_DB_USER");
    private static final String PASSWORD = System.getenv("TEST_DB_PASSWORD");

    private PostgresTestDatabase() {
    }

    static void migrate() throws LiquibaseException {
        requireDedicatedDatabase();
        new CommandScope(UpdateCommandStep.COMMAND_NAME)
            .addArgumentValue(DbUrlConnectionArgumentsCommandStep.URL_ARG, URL)
            .addArgumentValue(DbUrlConnectionArgumentsCommandStep.USERNAME_ARG, USER)
            .addArgumentValue(DbUrlConnectionArgumentsCommandStep.PASSWORD_ARG, PASSWORD)
            .addArgumentValue(UpdateCommandStep.CHANGELOG_FILE_ARG, CHANGELOG).execute();
    }

    private static void requireDedicatedDatabase() {
        if (URL == null || !URL.matches("jdbc:postgresql://(localhost|127[.]0[.]0[.]1):[0-9]+/customer_service_test")) {
            throw new IllegalStateException("Set TEST_DB_URL to a dedicated local customer_service_test database");
        }
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static Map<String, String> applicationProperties() {
        requireDedicatedDatabase();
        return Map.of("spring.datasource.url", URL, "spring.datasource.username", USER,
            "spring.datasource.password", PASSWORD);
    }
}
