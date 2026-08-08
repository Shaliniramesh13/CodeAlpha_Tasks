package com.chatbot.db;

import com.chatbot.config.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Simple JDBC connection factory for MySQL.
 * A fresh connection is opened per request/repository-call and closed
 * immediately after use (try-with-resources), which is safe and simple
 * for a project of this scale. For high load, swap this out for a
 * connection pool (HikariCP) without changing the repository API.
 */
public class DatabaseConnection {

    static {
        try {
            Class.forName(AppConfig.getInstance().getDbDriver());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC driver not found on classpath", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        AppConfig config = AppConfig.getInstance();
        return DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUsername(),
                config.getDbPassword()
        );
    }
}
