package com.akani.loadbalancer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LoadBalancerConfig {
    private static final Pattern BACKEND_PATTERN = Pattern.compile("\\{\\s*\"host\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"port\"\\s*:\\s*(\\d+)\\s*}");
    private static final Pattern INT_FIELD_PATTERN = Pattern.compile("\"%s\"\\s*:\\s*(\\d+)");

    private final List<Backend> backends;
    private final int healthCheckIntervalSeconds;
    private final int healthCheckTimeoutSeconds;
    private final int threadPoolSize;

    private LoadBalancerConfig(List<Backend> backends, int healthCheckIntervalSeconds, int healthCheckTimeoutSeconds, int threadPoolSize) {
        this.backends = List.copyOf(backends);
        this.healthCheckIntervalSeconds = healthCheckIntervalSeconds;
        this.healthCheckTimeoutSeconds = healthCheckTimeoutSeconds;
        this.threadPoolSize = threadPoolSize;
    }

    public static LoadBalancerConfig load(String path) {
        try {
            String json = Files.readString(Path.of(path));
            return fromJson(json);
        } catch (IOException e) {
            System.out.println("Could not read " + path + "; using localhost defaults");
            return defaultConfig();
        }
    }

    public static LoadBalancerConfig fromJson(String json) {
        List<Backend> backends = new ArrayList<>();
        Matcher matcher = BACKEND_PATTERN.matcher(json);
        while (matcher.find()) {
            backends.add(new Backend(matcher.group(1), Integer.parseInt(matcher.group(2))));
        }
        if (backends.isEmpty()) {
            throw new IllegalArgumentException("Config must contain at least one backend");
        }

        int interval = readInt(json, "healthCheckIntervalSeconds", 5);
        int timeout = readInt(json, "healthCheckTimeoutSeconds", 2);
        int poolSize = readInt(json, "threadPoolSize", 20);
        return new LoadBalancerConfig(backends, interval, timeout, poolSize);
    }

    public static LoadBalancerConfig defaultConfig() {
        return new LoadBalancerConfig(
                List.of(
                        new Backend("localhost", 8081),
                        new Backend("localhost", 8082),
                        new Backend("localhost", 8083)),
                5,
                2,
                20);
    }

    public List<Backend> backends() {
        return backends;
    }

    public int healthCheckIntervalSeconds() {
        return healthCheckIntervalSeconds;
    }

    public int healthCheckTimeoutSeconds() {
        return healthCheckTimeoutSeconds;
    }

    public int threadPoolSize() {
        return threadPoolSize;
    }

    private static int readInt(String json, String fieldName, int defaultValue) {
        Pattern pattern = Pattern.compile(INT_FIELD_PATTERN.pattern().formatted(fieldName));
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        return Integer.parseInt(matcher.group(1));
    }
}
