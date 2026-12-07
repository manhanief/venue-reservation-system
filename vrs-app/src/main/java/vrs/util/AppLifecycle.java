package vrs.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

/** Closes the connection pool and unregisters this app's JDBC driver when Tomcat stops or redeploys it (prevents a memory leak). */
@WebListener
public class AppLifecycle implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ConnectionFactory.shutdown();
        ClassLoader mine = Thread.currentThread().getContextClassLoader();
        for (Driver d : Collections.list(DriverManager.getDrivers())) {
            if (d.getClass().getClassLoader() == mine) {
                try {
                    DriverManager.deregisterDriver(d);
                } catch (SQLException e) {
                    sce.getServletContext().log("Could not unregister JDBC driver " + d, e);
                }
            }
        }
    }
}
