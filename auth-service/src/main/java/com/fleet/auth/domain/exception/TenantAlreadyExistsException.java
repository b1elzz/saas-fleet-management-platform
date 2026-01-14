package com.fleet.auth.domain.exception;

/**
 * Exception thrown when attempting to create a tenant that already exists.
 */
public class TenantAlreadyExistsException extends DomainException {
    
    public TenantAlreadyExistsException(String message) {
        super(message);
    }
}

