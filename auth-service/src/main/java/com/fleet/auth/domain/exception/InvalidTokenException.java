package com.fleet.auth.domain.exception;

/**
 * Exception thrown when a token is invalid or expired.
 */
public class InvalidTokenException extends DomainException {
    
    public InvalidTokenException(String message) {
        super(message);
    }
    
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}

