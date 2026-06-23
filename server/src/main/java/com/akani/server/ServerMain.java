package com.akani.server;

public class ServerMain {
    public static void main(String[] args) {
        int port = readInt(args, "--port", "PORT", 8080);
        int threadPoolSize = readInt(args, "--threads", "THREAD_POOL_SIZE", 10);
        new HttpServer(port, threadPoolSize).start();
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
