package com.akani.loadbalancer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LoadBalancer {
    private final int port;
    private final LoadBalancerConfig config;
    private final BackendRegistry registry;
    private final java.util.concurrent.ExecutorService executorService;
    private final ScheduledExecutorService healthCheckExecutor;
    private volatile boolean running;
    private ServerSocket serverSocket;

    public LoadBalancer(int port, LoadBalancerConfig config) {
        this.port = port;
        this.config = config;
        this.registry = new BackendRegistry(config.backends());
        this.executorService = Executors.newFixedThreadPool(config.threadPoolSize());
        this.healthCheckExecutor = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() {
        running = true;
        healthCheckExecutor.scheduleAtFixedRate(
                new HealthChecker(registry, config.healthCheckTimeoutSeconds()),
                0,
                config.healthCheckIntervalSeconds(),
                TimeUnit.SECONDS);

        try (ServerSocket socket = new ServerSocket(port)) {
            serverSocket = socket;
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop));
            System.out.println("Load balancer listening on port " + port);
            System.out.println("Configured backends: " + config.backends());

            while (running) {
                Socket clientSocket = socket.accept();
                executorService.submit(new ProxyHandler(clientSocket, registry));
            }
        } catch (IOException e) {
            if (running) {
                throw new IllegalStateException("Load balancer failed on port " + port, e);
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;
        closeServerSocket();
        healthCheckExecutor.shutdownNow();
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
            System.err.println("Could not close load balancer socket: " + e.getMessage());
        }
    }
}
