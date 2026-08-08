package com.chatbot.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Serves the static frontend (index.html, css/style.css, js/script.js)
 * directly from the backend's classpath resources (src/main/resources/static),
 * so the whole project runs as a single Java process on one port.
 *
 * Requests to "/" are mapped to "/index.html". Anything not found under
 * the "static" resource folder returns a 404.
 */
public class StaticFileHandler implements HttpHandler {

    private static final Map<String, String> CONTENT_TYPES = new HashMap<>();
    static {
        CONTENT_TYPES.put("html", "text/html; charset=utf-8");
        CONTENT_TYPES.put("css", "text/css; charset=utf-8");
        CONTENT_TYPES.put("js", "application/javascript; charset=utf-8");
        CONTENT_TYPES.put("json", "application/json; charset=utf-8");
        CONTENT_TYPES.put("svg", "image/svg+xml");
        CONTENT_TYPES.put("png", "image/png");
        CONTENT_TYPES.put("ico", "image/x-icon");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (path.equals("/")) {
            path = "/index.html";
        }

        // Basic safety: block attempts to escape the static resource folder
        if (path.contains("..")) {
            send404(exchange);
            return;
        }

        String resourcePath = "static" + path;

        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                send404(exchange);
                return;
            }

            byte[] bytes = is.readAllBytes();
            String extension = getExtension(path);
            String contentType = CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private void send404(HttpExchange exchange) throws IOException {
        String message = "404 Not Found";
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(404, message.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(message.getBytes());
        }
    }

    private String getExtension(String path) {
        int dotIndex = path.lastIndexOf('.');
        return dotIndex == -1 ? "" : path.substring(dotIndex + 1).toLowerCase();
    }
}
