package com.akani.server;

import java.time.Instant;
import java.util.Map;

public class Router {
    private final int port;

    public Router(int port) {
        this.port = port;
    }

    public HttpResponse route(HttpRequest request) {
        String method = request.method().toUpperCase();
        String path = request.path();

        if ("GET".equals(method) && "/".equals(path)) {
            return HttpResponse.okText("Welcome to my HTTP server on port " + port);
        }

        if ("GET".equals(method) && "/health".equals(path)) {
            String body = "{\"status\":\"ok\",\"port\":" + port + ",\"timestamp\":\"" + Instant.now() + "\"}";
            return HttpResponse.okJson(body);
        }

        if ("GET".equals(method) && "/echo".equals(path)) {
            return HttpResponse.okJson(headersToJson(request.headers()));
        }

        if ("POST".equals(method) && "/echo".equals(path)) {
            return HttpResponse.okText(request.body());
        }

        return HttpResponse.notFound();
    }

    private String headersToJson(Map<String, String> headers) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> header : headers.entrySet()) {
            if (!first) {
                json.append(',');
            }
            json.append('"')
                    .append(escapeJson(header.getKey()))
                    .append("\":\"")
                    .append(escapeJson(header.getValue()))
                    .append('"');
            first = false;
        }
        json.append('}');
        return json.toString();
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
