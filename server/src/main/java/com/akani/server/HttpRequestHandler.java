package com.akani.server;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class HttpRequestHandler implements Runnable {
    private static final int SOCKET_TIMEOUT_MS = 10_000;

    private final Socket socket;
    private final HttpParser parser;
    private final Router router;

    public HttpRequestHandler(Socket socket, Router router) {
        this.socket = socket;
        this.parser = new HttpParser();
        this.router = router;
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();
        HttpResponse response = null;
        String method = "-";
        String path = "-";

        try {
            socket.setSoTimeout(SOCKET_TIMEOUT_MS);
            HttpRequest request = parser.parse(socket.getInputStream());
            method = request.method();
            path = request.path();
            response = router.route(request);
        } catch (SocketTimeoutException e) {
            response = HttpResponse.badRequest("Request timed out");
        } catch (BadRequestException e) {
            response = HttpResponse.badRequest(e.getMessage());
        } catch (Exception e) {
            response = HttpResponse.internalError();
            System.err.println("Request failed: " + e.getMessage());
        } finally {
            writeResponse(response);
            closeSocket();
            long durationMs = System.currentTimeMillis() - startTime;
            int status = response == null ? 500 : response.statusCode();
            System.out.println(method + " " + path + " -> " + status + " (" + durationMs + " ms)");
        }
    }

    private void writeResponse(HttpResponse response) {
        if (response == null || socket.isClosed()) {
            return;
        }
        try {
            OutputStream outputStream = socket.getOutputStream();
            outputStream.write(response.toBytes());
            outputStream.flush();
        } catch (IOException e) {
            System.err.println("Could not write response: " + e.getMessage());
        }
    }

    private void closeSocket() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Already closed.
        }
    }
}
