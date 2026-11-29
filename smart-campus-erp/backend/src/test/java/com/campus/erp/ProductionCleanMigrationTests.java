package com.campus.erp;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "POSTGRES_LIVE", matches = "true")
class ProductionCleanMigrationTests {

    private static final String URL = System.getenv().getOrDefault(
            "CAMPUS_TEST_DB_URL", "jdbc:postgresql://localhost:5433/campus_erp");
    private static final String USER = System.getenv().getOrDefault("CAMPUS_TEST_DB_USERNAME", "campus_admin");
    private static final String PASSWORD = System.getenv().getOrDefault("CAMPUS_TEST_DB_PASSWORD", "campus_dev_password");

    @Test
    void cleanProductionMigrationsReachLatestVersionWithoutBusinessRows() throws Exception {
        String schema = "campus_clean_audit_" + UUID.randomUUID().toString().replace("-", "");
        try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
             var statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA \"" + schema + "\"");
        }

        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(URL, USER, PASSWORD)
                    .locations("classpath:db/migration-clean")
                    .schemas(schema)
                    .defaultSchema(schema)
                    .createSchemas(false)
                    .load();

            var result = flyway.migrate();
            assertThat(result.migrationsExecuted).isEqualTo(31);
            assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("31");

            try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
                 var tables = connection.prepareStatement(
                         "SELECT table_name FROM information_schema.tables " +
                                 "WHERE table_schema = ? AND table_type = 'BASE TABLE' " +
                                 "AND table_name <> 'flyway_schema_history'")) {
                tables.setString(1, schema);
                try (ResultSet resultSet = tables.executeQuery()) {
                    while (resultSet.next()) {
                        String table = resultSet.getString("table_name");
                        try (var count = connection.createStatement();
                             var rows = count.executeQuery("SELECT COUNT(*) FROM \"" + schema + "\".\"" + table + "\"")) {
                            rows.next();
                            assertThat(rows.getLong(1))
                                    .as("clean production migration table %s must not contain fixture rows", table)
                                    .isZero();
                        }
                    }
                }
            }
        } finally {
            try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
                 var statement = connection.createStatement()) {
                statement.execute("DROP SCHEMA IF EXISTS \"" + schema + "\" CASCADE");
            }
        }
    }
}

