package com.fleet.fleet.domain.exception;

/**
 * Exception thrown when trying to create a driver that already exists.
 */
public class DriverAlreadyExistsException extends RuntimeException {

    private final String identifier;
    private final String identifierType;

    public DriverAlreadyExistsException(String identifier, String identifierType) {
        super("Driver with " + identifierType + " already exists: " + identifier);
        this.identifier = identifier;
        this.identifierType = identifierType;
    }

    public static DriverAlreadyExistsException byEmail(String email) {
        return new DriverAlreadyExistsException(email, "email");
    }

    public static DriverAlreadyExistsException byDocument(String documentNumber) {
        return new DriverAlreadyExistsException(documentNumber, "document number");
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getIdentifierType() {
        return identifierType;
    }
}

