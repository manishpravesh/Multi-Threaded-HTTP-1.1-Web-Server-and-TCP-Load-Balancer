package com.akani.loadbalancer;

public class NoBackendAvailableException extends RuntimeException {
    public NoBackendAvailableException() {
        super("No healthy backend is available");
    }
}
