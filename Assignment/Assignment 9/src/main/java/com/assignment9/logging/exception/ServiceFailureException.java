package com.assignment9.logging.exception;

public class ServiceFailureException extends RuntimeException {
    public ServiceFailureException(String message) {
        super(message);
    }
}
