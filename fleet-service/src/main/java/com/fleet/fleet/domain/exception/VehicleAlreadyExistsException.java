package com.fleet.fleet.domain.exception;

/**
 * Exception thrown when trying to create a vehicle that already exists.
 */
public class VehicleAlreadyExistsException extends RuntimeException {

    private final String licensePlate;

    public VehicleAlreadyExistsException(String licensePlate) {
        super("Vehicle with license plate already exists: " + licensePlate);
        this.licensePlate = licensePlate;
    }

    public String getLicensePlate() {
        return licensePlate;
    }
}

