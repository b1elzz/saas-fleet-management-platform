package com.fleet.fleet.domain.exception;

/**
 * Exception thrown when an operation cannot be performed due to business rules.
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}

