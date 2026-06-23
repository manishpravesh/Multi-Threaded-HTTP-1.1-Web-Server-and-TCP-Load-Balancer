package com.akani.loadbalancer;

import java.util.Objects;

public class Backend {
    private final String host;
    private final int port;

    public Backend(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    public String address() {
        return host + ":" + port;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Backend backend)) {
            return false;
        }
        return port == backend.port && Objects.equals(host, backend.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(host, port);
    }

    @Override
    public String toString() {
        return address();
    }
}
