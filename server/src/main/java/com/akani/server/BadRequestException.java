package com.akani.server;

public class BadRequestException extends Exception {
    public BadRequestException(String message) {
        super(message);
    }
}
