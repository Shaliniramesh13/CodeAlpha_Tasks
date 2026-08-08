package com.sgt.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection.java
 * Centralizes JDBC connection creation - including the MySQL *port*
 * setup, which is now fully externalized instead of hard-coded.
 *
 * Settings are read, in priority order, from:
 *   1. db.properties next to the runnable jar / current working directory
 *      -> lets you change the port, host, or credentials after the app
 *         is built, with no recompiling required.
 *   2. db.properties bundled on the classpath
 *      (src/main/resources/db.properties)
 *   3. Built-in defaults below, if neither file can be found.
 *
 * Recognized keys (any omitted key falls back to its default):
 *   db.host=localhost
 *   db.port=3306
 *   db.name=student_grade_tracker
 *   db.user=root
 *   db.password=root
 *   db.useSSL=false
 *   db.serverTimezone=UTC
 */
public class DBConnection {

    private static final String CONFIG_FILE_NAME = "db.properties";

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_NAME = "student_grade_tracker";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";
    private static final String DEFAULT_USE_SSL = "false";
    private static final String DEFAULT_TIMEZONE = "UTC";

    private static final String HOST;
    private static final String PORT;
    private static final String NAME;
    private static final String USER;
    private static final String PASSWORD;
    private static final String DB_URL;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j to the classpath.", e);
        }

        Properties props = loadProperties();

        HOST = props.getProperty("db.host", DEFAULT_HOST);
        PORT = props.getProperty("db.port", DEFAULT_PORT);
        NAME = props.getProperty("db.name", DEFAULT_NAME);
        USER = props.getProperty("db.user", DEFAULT_USER);
        PASSWORD = props.getProperty("db.password", DEFAULT_PASSWORD);
        String useSSL = props.getProperty("db.useSSL", DEFAULT_USE_SSL);
        String timezone = props.getProperty("db.serverTimezone", DEFAULT_TIMEZONE);

        DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME
                + "?useSSL=" + useSSL
                + "&serverTimezone=" + timezone
                + "&allowPublicKeyRetrieval=true";

        System.out.println("[DBConnection] Connecting to " + HOST + ":" + PORT + "/" + NAME);
    }

    private DBConnection() {
        // utility class - no instances
    }

    /**
     * Loads db.properties. Checks the external file next to the working
     * directory / jar first (so the port can be changed post-deployment),
     * then falls back to the copy bundled on the classpath.
     */
    private static Properties loadProperties() {
        Properties props = new Properties();

        Path externalFile = Path.of(CONFIG_FILE_NAME);
        if (Files.isReadable(externalFile)) {
            try (InputStream in = Files.newInputStream(externalFile)) {
                props.load(in);
                System.out.println("[DBConnection] Using external " + externalFile.toAbsolutePath());
                return props;
            } catch (IOException e) {
                System.err.println("[DBConnection] Could not read " + externalFile.toAbsolutePath()
                        + ": " + e.getMessage() + " - falling back to bundled defaults.");
            }
        }

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE_NAME)) {
            if (in != null) {
                props.load(in);
                System.out.println("[DBConnection] Using bundled classpath db.properties");
            } else {
                System.out.println("[DBConnection] No db.properties found anywhere - using built-in defaults ("
                        + DEFAULT_HOST + ":" + DEFAULT_PORT + ")");
            }
        } catch (IOException e) {
            System.err.println("[DBConnection] Could not read classpath db.properties: " + e.getMessage());
        }

        return props;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    /** Exposed so the UI (e.g. About panel) can display the active connection target. */
    public static String getHost() {
        return HOST;
    }

    public static int getPort() {
        return Integer.parseInt(PORT);
    }

    public static String getDatabaseName() {
        return NAME;
    }
}
