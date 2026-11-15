package vrs.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections to Oracle.
 *
 * Settings come from src/main/resources/db.properties and can be overridden with the
 * environment variables VRS_DB_URL, VRS_DB_USER and VRS_DB_PASSWORD (so real passwords
 * do not have to be stored in the project).
 *
 * Every DAO method opens a connection with try-with-resources, so it is always closed.
 */
public final class ConnectionFactory {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties p = new Properties();
        try (InputStream in = ConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Cannot read db.properties: " + e.getMessage());
        }
        URL = env("VRS_DB_URL", p.getProperty("db.url"));
        USER = env("VRS_DB_USER", p.getProperty("db.user"));
        PASSWORD = env("VRS_DB_PASSWORD", p.getProperty("db.password"));
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Oracle JDBC driver (ojdbc11) is missing from the WAR");
        }
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
