package com.akani.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class HttpServer {
    private final int port;
    private final int threadPoolSize;
    private final ExecutorService executorService;
    private final Router router;
    private volatile boolean running;
    private ServerSocket serverSocket;

    public HttpServer(int port, int threadPoolSize) {
        this.port = port;
        this.threadPoolSize = threadPoolSize;
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);
        this.router = new Router(port);
    }

    public void start() {
        running = true;
        try (ServerSocket socket = new ServerSocket(port)) {
            serverSocket = socket;
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop));
            System.out.println("HTTP server listening on port " + port + " with " + threadPoolSize + " worker threads");

            while (running) {
                Socket clientSocket = socket.accept();
                executorService.submit(new HttpRequestHandler(clientSocket, router));
            }
        } catch (IOException e) {
            if (running) {
                throw new IllegalStateException("HTTP server failed on port " + port, e);
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;
        closeServerSocket();
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executorService.shutdownNow();
        }
    }

    private void closeServerSocket() {
        if (serverSocket == null || serverSocket.isClosed()) {
            return;
        }
        try {
            serverSocket.close();
        } catch (IOException e) {
            System.err.println("Could not close server socket: " + e.getMessage());
        }
    }
}
