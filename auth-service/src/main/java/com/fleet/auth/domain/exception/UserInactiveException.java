package com.fleet.auth.domain.exception;

/**
 * Exception thrown when a user is inactive.
 */
public class UserInactiveException extends DomainException {
    
    public UserInactiveException(String message) {
        super(message);
    }
}

