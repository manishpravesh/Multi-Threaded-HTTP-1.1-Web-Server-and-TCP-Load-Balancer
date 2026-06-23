package com.akani.loadbalancer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ProxyHandler implements Runnable {
    private static final int CONNECT_TIMEOUT_MS = 2_000;
    private static final int BUFFER_SIZE = 8 * 1024;

    private final Socket clientSocket;
    private final BackendRegistry registry;

    public ProxyHandler(Socket clientSocket, BackendRegistry registry) {
        this.clientSocket = clientSocket;
        this.registry = registry;
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();
        Backend backend = null;

        try {
            backend = registry.getNextBackend();
            Socket backendSocket = new Socket();
            backendSocket.connect(new InetSocketAddress(backend.host(), backend.port()), CONNECT_TIMEOUT_MS);

            Thread clientToBackend = new Thread(() -> copy(clientSocket, backendSocket), "client-to-backend");
            Thread backendToClient = new Thread(() -> copy(backendSocket, clientSocket), "backend-to-client");

            clientToBackend.start();
            backendToClient.start();

            backendToClient.join();
            closeQuietly(clientSocket);
            closeQuietly(backendSocket);
            clientToBackend.join(1000);
        } catch (NoBackendAvailableException e) {
            writeServiceUnavailable(clientSocket);
        } catch (Exception e) {
            System.err.println("Proxy failed: " + e.getMessage());
            closeQuietly(clientSocket);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            String target = backend == null ? "none" : backend.address();
            System.out.println("Proxied request to " + target + " (" + durationMs + " ms)");
        }
    }

    private void copy(Socket source, Socket destination) {
        try {
            InputStream inputStream = source.getInputStream();
            OutputStream outputStream = destination.getOutputStream();
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                outputStream.flush();
            }
        } catch (IOException ignored) {
            // Socket closure is expected when either side finishes the HTTP exchange.
        } finally {
            shutdownOutput(destination);
        }
    }

    private void writeServiceUnavailable(Socket socket) {
        String body = "503 Service Unavailable";
        String response = "HTTP/1.1 503 Service Unavailable\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n"
                + "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n"
                + body;
        try {
            OutputStream outputStream = socket.getOutputStream();
            outputStream.write(response.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        } catch (IOException e) {
            System.err.println("Could not write 503 response: " + e.getMessage());
        } finally {
            closeQuietly(socket);
        }
    }

    private void shutdownOutput(Socket socket) {
        try {
            if (!socket.isClosed()) {
                socket.shutdownOutput();
            }
        } catch (IOException ignored) {
            // Already closed.
        }
    }

    private void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Already closed.
        }
    }
}
