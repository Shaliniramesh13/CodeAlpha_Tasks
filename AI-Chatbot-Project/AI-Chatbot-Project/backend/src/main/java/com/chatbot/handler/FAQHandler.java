package com.chatbot.handler;

import com.chatbot.db.FAQRepository;
import com.chatbot.model.FAQ;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Handles:
 *   GET  /api/faqs        -> list all trained FAQ entries
 *   POST /api/faqs        -> add ("train") a new FAQ entry
 *
 * Body for POST:
 *   { "question": "...", "keywords": "kw1,kw2", "answer": "...", "category": "General" }
 */
public class FAQHandler implements HttpHandler {

    private final FAQRepository faqRepository;

    public FAQHandler(FAQRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HandlerUtil.applyCorsHeaders(exchange);
        String method = exchange.getRequestMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            if ("GET".equalsIgnoreCase(method)) {
                handleGet(exchange);
            } else if ("POST".equalsIgnoreCase(method)) {
                handlePost(exchange);
            } else {
                HandlerUtil.sendJson(exchange, 405, new JSONObject().put("error", "Method not allowed"));
            }
        } catch (Exception e) {
            System.err.println("[FAQHandler] Error: " + e.getMessage());
            HandlerUtil.sendJson(exchange, 500, new JSONObject().put("error", "Internal server error"));
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        List<FAQ> faqs = faqRepository.getAllFAQs();
        JSONArray array = new JSONArray();
        for (FAQ faq : faqs) {
            JSONObject obj = new JSONObject();
            obj.put("id", faq.getId());
            obj.put("question", faq.getQuestion());
            obj.put("keywords", faq.getKeywords());
            obj.put("answer", faq.getAnswer());
            obj.put("category", faq.getCategory());
            array.put(obj);
        }
        HandlerUtil.sendJson(exchange, 200, new JSONObject().put("faqs", array));
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        String body;
        try (InputStream is = exchange.getRequestBody()) {
            body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
        JSONObject json = new JSONObject(body);

        FAQ faq = new FAQ();
        faq.setQuestion(json.optString("question", ""));
        faq.setKeywords(json.optString("keywords", ""));
        faq.setAnswer(json.optString("answer", ""));
        faq.setCategory(json.optString("category", "General"));

        if (faq.getQuestion().isEmpty() || faq.getAnswer().isEmpty()) {
            HandlerUtil.sendJson(exchange, 400, new JSONObject().put("error", "question and answer are required"));
            return;
        }

        boolean added = faqRepository.addFAQ(faq);
        if (added) {
            HandlerUtil.sendJson(exchange, 201, new JSONObject().put("message", "FAQ added successfully"));
        } else {
            HandlerUtil.sendJson(exchange, 500, new JSONObject().put("error", "Failed to add FAQ"));
        }
    }
}
