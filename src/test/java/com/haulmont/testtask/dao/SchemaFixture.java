package com.haulmont.testtask.dao;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * In-memory HSQLDB fixture: creates a unique database and loads the project's DDL script.
 *
 * <p>The schema is applied statement by statement, with statements separated by blank lines.
 * That splitting is required: {@code create-tables.sql} contains triggers with
 * {@code BEGIN ATOMIC ...; ...; END} bodies, so splitting on semicolons would break them, and
 * {@code RUNSCRIPT} is not available through JDBC in the HSQLDB artifact published to Maven Central.
 */
final class SchemaFixture {

    private static final String SCHEMA = "/com/haulmont/testtask/sql-scripts/create-tables.sql";
    private static int counter;

    private SchemaFixture() {
    }

    /** Creates a fresh in-memory database and returns its JDBC URL. */
    static synchronized String freshDatabase() {
        String url = "jdbc:hsqldb:mem:t_" + counter++ + '_' + System.nanoTime() + ";DB_CLOSE_DELAY=-1";
        try (Connection connection = DriverManager.getConnection(url, "SA", "")) {
            apply(connection, read(SCHEMA));
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Cannot prepare the test database", e);
        }
        return url;
    }

    private static String read(String resource) throws IOException {
        try (InputStream in = SchemaFixture.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Resource not found on classpath: " + resource);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void apply(Connection connection, String script) throws SQLException {
        for (String block : script.split("\\n\\s*\\n")) {
            String statement = block.trim();
            if (statement.isEmpty()) {
                continue;
            }
            try (Statement s = connection.createStatement()) {
                s.execute(statement);
            }
        }
    }
}
