package com.akani.loadbalancer;

public class LoadBalancerMain {
    public static void main(String[] args) {
        String configPath = readString(args, "--config", "BACKENDS_CONFIG", "backends.json");
        LoadBalancerConfig config = LoadBalancerConfig.load(configPath);
        int port = readInt(args, "--port", "PORT", 8080);
        new LoadBalancer(port, config).start();
    }

    private static String readString(String[] args, String flagName, String environmentName, String defaultValue) {
        String value = readFlag(args, flagName);
        if (value == null) {
            value = System.getenv(environmentName);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    private static int readInt(String[] args, String flagName, String environmentName, int defaultValue) {
        String value = readFlag(args, flagName);
        if (value == null) {
            value = System.getenv(environmentName);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    private static String readFlag(String[] args, String flagName) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flagName.equals(args[i])) {
                return args[i + 1];
            }
        }
        return null;
    }
}
