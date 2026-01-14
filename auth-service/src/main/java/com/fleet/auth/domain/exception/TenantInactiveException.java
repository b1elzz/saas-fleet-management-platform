package com.fleet.auth.domain.exception;

/**
 * Exception thrown when a tenant is inactive.
 */
public class TenantInactiveException extends DomainException {
    
    public TenantInactiveException(String message) {
        super(message);
    }
}

