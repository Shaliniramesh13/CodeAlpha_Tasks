package com.chatbot;

import com.chatbot.config.AppConfig;
import com.chatbot.server.ChatServer;

/**
 * Entry point for the AI Chatbot backend.
 * Run with:  mvn clean package  then  java -jar target/ai-chatbot-backend.jar
 * (or run this class directly from your IDE)
 */
public class ChatbotApplication {

    public static void main(String[] args) {
        try {
            int port = AppConfig.getInstance().getServerPort();
            ChatServer server = new ChatServer(port);
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start AI Chatbot backend: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
