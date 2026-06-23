package com.akani.loadbalancer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class HealthChecker implements Runnable {
    private final BackendRegistry registry;
    private final int timeoutMillis;

    public HealthChecker(BackendRegistry registry, int timeoutSeconds) {
        this.registry = registry;
        this.timeoutMillis = timeoutSeconds * 1000;
    }

    @Override
    public void run() {
        for (Backend backend : registry.allBackends()) {
            if (isHealthy(backend)) {
                registry.markUp(backend);
            } else {
                registry.markDown(backend);
            }
        }
    }

    private boolean isHealthy(Backend backend) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(backend.host(), backend.port()), timeoutMillis);
            socket.setSoTimeout(timeoutMillis);

            OutputStream outputStream = socket.getOutputStream();
            String request = "GET /health HTTP/1.1\r\n"
                    + "Host: " + backend.address() + "\r\n"
                    + "Connection: close\r\n"
                    + "\r\n";
            outputStream.write(request.getBytes(StandardCharsets.US_ASCII));
            outputStream.flush();

            InputStream inputStream = socket.getInputStream();
            byte[] response = inputStream.readNBytes(64);
            String statusLine = new String(response, StandardCharsets.US_ASCII);
            return statusLine.startsWith("HTTP/1.1 200");
        } catch (IOException e) {
            return false;
        }
    }
}
