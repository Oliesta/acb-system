package io.github.oliesta.acb;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.flywaydb.core.Flyway;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/** One real PostgreSQL for all tests, set up with the same account script and migrations as production. */
public final class TestDatabase {

    public static final String OWNER = "acb_owner";
    static final String APP = "acb_app";
    static final String PASSWORD = "test-only";

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18.7-alpine")
            .withUsername("postgres")
            .withEnv("ACB_OWNER_PASSWORD", PASSWORD)
            .withEnv("ACB_APP_PASSWORD", PASSWORD)
            .withCopyFileToContainer(
                    MountableFile.forHostPath("../database/init/01-accounts.sh", 0755),
                    "/docker-entrypoint-initdb.d/01-accounts.sh");

    static {
        CONTAINER.start();
        Flyway.configure()
                .dataSource(url(), OWNER, PASSWORD)
                .locations("filesystem:../database/migrations")
                .load()
                .migrate();
    }

    private TestDatabase() {}

    static String url() {
        return "jdbc:postgresql://" + CONTAINER.getHost() + ":" + CONTAINER.getMappedPort(5432) + "/acb";
    }

    public static Connection connectAs(String account) throws SQLException {
        return DriverManager.getConnection(url(), account, PASSWORD);
    }
}
