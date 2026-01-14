package com.fleet.fleet.domain.exception;

import java.util.UUID;

/**
 * Exception thrown when a driver is not found.
 */
public class DriverNotFoundException extends RuntimeException {

    private final UUID driverId;

    public DriverNotFoundException(UUID driverId) {
        super("Driver not found with id: " + driverId);
        this.driverId = driverId;
    }

    public DriverNotFoundException(String message) {
        super(message);
        this.driverId = null;
    }

    public UUID getDriverId() {
        return driverId;
    }
}

