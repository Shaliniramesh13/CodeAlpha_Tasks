package com.chatbot.handler;

import com.chatbot.service.ChatbotService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Handles POST /api/chat
 * Request body:  { "sessionId": "abc123", "message": "hello" }
 * Response body: { "response": "...", "confidence": 0.82, "matchType": "FAQ_MATCH" }
 */
public class ChatHandler implements HttpHandler {

    private final ChatbotService chatbotService;

    public ChatHandler(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HandlerUtil.applyCorsHeaders(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            HandlerUtil.sendJson(exchange, 405, new JSONObject().put("error", "Method not allowed. Use POST."));
            return;
        }

        try {
            String body = readBody(exchange);
            JSONObject requestJson = new JSONObject(body);
            String sessionId = requestJson.optString("sessionId", "default-session");
            String message = requestJson.optString("message", "");

            ChatbotService.ChatResult result = chatbotService.getResponse(sessionId, message);

            JSONObject responseJson = new JSONObject();
            responseJson.put("response", result.response);
            responseJson.put("confidence", Math.round(result.confidence * 100.0) / 100.0);
            responseJson.put("matchType", result.matchType);

            HandlerUtil.sendJson(exchange, 200, responseJson);

        } catch (Exception e) {
            System.err.println("[ChatHandler] Error: " + e.getMessage());
            HandlerUtil.sendJson(exchange, 500, new JSONObject().put("error", "Internal server error"));
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
