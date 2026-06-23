package com.akani.server;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private final int statusCode;
    private final String statusText;
    private final String contentType;
    private final byte[] body;

    private HttpResponse(int statusCode, String statusText, String contentType, String body) {
        this.statusCode = statusCode;
        this.statusText = statusText;
        this.contentType = contentType;
        this.body = body.getBytes(StandardCharsets.UTF_8);
    }

    public static HttpResponse okText(String body) {
        return new HttpResponse(200, "OK", "text/plain; charset=utf-8", body);
    }

    public static HttpResponse okJson(String body) {
        return new HttpResponse(200, "OK", "application/json; charset=utf-8", body);
    }

    public static HttpResponse notFound() {
        return new HttpResponse(404, "Not Found", "text/plain; charset=utf-8", "404 Not Found");
    }

    public static HttpResponse badRequest(String message) {
        return new HttpResponse(400, "Bad Request", "text/plain; charset=utf-8", message);
    }

    public static HttpResponse internalError() {
        return new HttpResponse(500, "Internal Server Error", "text/plain; charset=utf-8", "500 Internal Server Error");
    }

    public int statusCode() {
        return statusCode;
    }

    public byte[] toBytes() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Date", DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneOffset.UTC)));
        headers.put("Content-Type", contentType);
        headers.put("Content-Length", String.valueOf(body.length));
        headers.put("Connection", "close");

        StringBuilder response = new StringBuilder();
        response.append("HTTP/1.1 ")
                .append(statusCode)
                .append(' ')
                .append(statusText)
                .append("\r\n");

        for (Map.Entry<String, String> header : headers.entrySet()) {
            response.append(header.getKey())
                    .append(": ")
                    .append(header.getValue())
                    .append("\r\n");
        }
        response.append("\r\n");

        byte[] headerBytes = response.toString().getBytes(StandardCharsets.US_ASCII);
        byte[] bytes = new byte[headerBytes.length + body.length];
        System.arraycopy(headerBytes, 0, bytes, 0, headerBytes.length);
        System.arraycopy(body, 0, bytes, headerBytes.length, body.length);
        return bytes;
    }
}
