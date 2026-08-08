package com.chatbot.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads application configuration from application.properties.
 * Centralizes DB credentials, server port and chatbot tuning parameters
 * so nothing is hard-coded across the codebase.
 */
public class AppConfig {

    private static final Properties PROPS = new Properties();
    private static AppConfig instance;

    private AppConfig() {
        try (InputStream input = AppConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("application.properties not found on classpath");
            }
            PROPS.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public String getDbUrl() {
        return PROPS.getProperty("db.url");
    }

    public String getDbUsername() {
        return PROPS.getProperty("db.username");
    }

    public String getDbPassword() {
        return PROPS.getProperty("db.password");
    }

    public String getDbDriver() {
        return PROPS.getProperty("db.driver");
    }

    public int getServerPort() {
        return Integer.parseInt(PROPS.getProperty("server.port", "8080"));
    }

    public double getConfidenceThreshold() {
        return Double.parseDouble(PROPS.getProperty("chatbot.confidence.threshold", "0.35"));
    }

    public String getChatbotName() {
        return PROPS.getProperty("chatbot.name", "AI Assistant");
    }
}
