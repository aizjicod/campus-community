package com.campuscommunity.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections. Always close them with try-with-resources:
 *
 * <pre>
 * try (Connection connection = DBUtil.getConnection()) {
 *     return categoryDao.findAll(connection);
 * }
 * </pre>
 */
public final class DBUtil {

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            // Tomcat does not register drivers found in WEB-INF/lib by itself.
            Class.forName(AppConfig.get("db.driver"));
            return DriverManager.getConnection(
                    AppConfig.get("db.url"),
                    AppConfig.get("db.username"),
                    AppConfig.get("db.password"));
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found", e);
        } catch (IllegalStateException e) {
            throw new SQLException("Database is not configured: " + e.getMessage(), e);
        }
    }

    public static boolean isAvailable() throws SQLException {
        try (Connection connection = getConnection()) {
            return connection.isValid(2);
        }
    }
}
