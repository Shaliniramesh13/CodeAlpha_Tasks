package com.chatbot.server;

import com.chatbot.db.FAQRepository;
import com.chatbot.handler.ChatHandler;
import com.chatbot.handler.FAQHandler;
import com.chatbot.handler.StaticFileHandler;
import com.chatbot.service.ChatbotService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Boots a lightweight HTTP server (JDK built-in com.sun.net.httpserver,
 * no external web-framework dependency needed) and wires up the REST
 * routes consumed by the HTML/CSS/JS frontend.
 */
public class ChatServer {

    private final int port;
    private HttpServer server;

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        ChatbotService chatbotService = new ChatbotService();
        FAQRepository faqRepository = chatbotService.getFaqRepository();

        server.createContext("/api/chat", new ChatHandler(chatbotService));
        server.createContext("/api/faqs", new FAQHandler(faqRepository));

        // Serves index.html, css/style.css, js/script.js from classpath resources/static
        // so the whole app (frontend + backend) runs from this single server/port.
        server.createContext("/", new StaticFileHandler());

        // Simple health check endpoint
        server.createContext("/api/health", exchange -> {
            String response = "{\"status\":\"UP\"}";
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            try (var os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("=================================================");
        System.out.println(" AI Chatbot is running!");
        System.out.println(" Open the chat UI at: http://localhost:" + port);
        System.out.println(" API Endpoints:");
        System.out.println("   POST /api/chat   - send a message to the bot");
        System.out.println("   GET  /api/faqs   - list trained FAQ entries");
        System.out.println("   POST /api/faqs   - train the bot with a new FAQ");
        System.out.println("   GET  /api/health - health check");
        System.out.println("=================================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
