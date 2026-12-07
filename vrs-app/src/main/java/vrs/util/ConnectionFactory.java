package vrs.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import oracle.ucp.UniversalConnectionPoolException;
import oracle.ucp.admin.UniversalConnectionPoolManagerImpl;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

/**
 * Opens JDBC connections to Oracle.
 *
 * Settings come from src/main/resources/db.properties and can be overridden with the
 * environment variables VRS_DB_URL, VRS_DB_USER and VRS_DB_PASSWORD (so real passwords
 * do not have to be stored in the project).
 *
 * Connections come from an Oracle UCP pool. Opening a brand-new Oracle connection for every
 * request made Oracle refuse connections (ORA-12516) when pages loaded quickly; the pool keeps a
 * few connections open and reuses them. Every DAO method still uses try-with-resources: close()
 * hands the connection back to the pool instead of ending it.
 */
public final class ConnectionFactory {

    private static final String POOL_NAME = "vrs-pool";
    private static final PoolDataSource POOL;

    static {
        Properties p = new Properties();
        try (InputStream in = ConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Cannot read db.properties: " + e.getMessage());
        }
        try {
            POOL = PoolDataSourceFactory.getPoolDataSource();
            POOL.setConnectionPoolName(POOL_NAME);
            POOL.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
            POOL.setURL(env("VRS_DB_URL", p.getProperty("db.url")));
            POOL.setUser(env("VRS_DB_USER", p.getProperty("db.user")));
            POOL.setPassword(env("VRS_DB_PASSWORD", p.getProperty("db.password")));
            POOL.setInitialPoolSize(2);
            POOL.setMinPoolSize(2);
            POOL.setMaxPoolSize(20);
            POOL.setInactiveConnectionTimeout(300);   // seconds; close spare idle connections
            POOL.setValidateConnectionOnBorrow(true);   // skip connections broken by a database restart
        } catch (SQLException e) {
            throw new ExceptionInInitializerError("Cannot set up the connection pool: " + e.getMessage());
        }
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        Connection c = POOL.getConnection();
        // A service may have turned auto-commit off for its transaction before giving this
        // connection back. Turn it on again, so a plain save by the next borrower is committed.
        c.setAutoCommit(true);
        return c;
    }

    /** Closes the pool's connections. Called when Tomcat stops or redeploys the app. */
    public static void shutdown() {
        try {
            UniversalConnectionPoolManagerImpl.getUniversalConnectionPoolManager().destroyConnectionPool(POOL_NAME);
        } catch (UniversalConnectionPoolException e) {
            // The pool was never started (no page used the database); nothing to close.
        }
    }

    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
