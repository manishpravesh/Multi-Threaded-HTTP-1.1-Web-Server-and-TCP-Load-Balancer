package com.akani.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

public class HttpParser {
    private static final int MAX_HEADER_BYTES = 16 * 1024;
    private static final int MAX_BODY_BYTES = 1024 * 1024;

    public HttpRequest parse(InputStream inputStream) throws IOException, BadRequestException {
        byte[] headerBytes = readHeaders(inputStream);
        String headerText = new String(headerBytes, StandardCharsets.US_ASCII);
        String headerSection = headerText.substring(0, headerText.length() - 4);
        String[] lines = headerSection.split("\r\n");

        if (lines.length == 0 || lines[0].isBlank()) {
            throw new BadRequestException("Missing request line");
        }

        String[] requestParts = lines[0].trim().split("\\s+");
        if (requestParts.length != 3) {
            throw new BadRequestException("Invalid request line");
        }

        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            int colonIndex = line.indexOf(':');
            if (colonIndex <= 0) {
                throw new BadRequestException("Invalid header line");
            }
            String name = line.substring(0, colonIndex).trim();
            String value = line.substring(colonIndex + 1).trim();
            headers.put(name, value);
        }

        int contentLength = readContentLength(headers);
        byte[] bodyBytes = readExactly(inputStream, contentLength);
        String body = new String(bodyBytes, StandardCharsets.UTF_8);

        return new HttpRequest(requestParts[0], requestParts[1], requestParts[2], headers, body);
    }

    private byte[] readHeaders(InputStream inputStream) throws IOException, BadRequestException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        while ((b = inputStream.read()) != -1) {
            buffer.write(b);
            if (buffer.size() > MAX_HEADER_BYTES) {
                throw new BadRequestException("Headers too large");
            }
            byte[] bytes = buffer.toByteArray();
            int size = bytes.length;
            if (size >= 4
                    && bytes[size - 4] == '\r'
                    && bytes[size - 3] == '\n'
                    && bytes[size - 2] == '\r'
                    && bytes[size - 1] == '\n') {
                return bytes;
            }
        }
        throw new BadRequestException("Request ended before headers completed");
    }

    private int readContentLength(Map<String, String> headers) throws BadRequestException {
        String value = headers.get("Content-Length");
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            int contentLength = Integer.parseInt(value);
            if (contentLength < 0 || contentLength > MAX_BODY_BYTES) {
                throw new BadRequestException("Invalid body length");
            }
            return contentLength;
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid Content-Length");
        }
    }

    private byte[] readExactly(InputStream inputStream, int length) throws IOException, BadRequestException {
        byte[] body = new byte[length];
        int offset = 0;
        while (offset < length) {
            int read = inputStream.read(body, offset, length - offset);
            if (read == -1) {
                throw new BadRequestException("Request body ended early");
            }
            offset += read;
        }
        return body;
    }
}
