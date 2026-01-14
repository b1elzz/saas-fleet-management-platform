package com.fleet.fleet.domain.exception;

import java.util.UUID;

/**
 * Exception thrown when a vehicle is not found.
 */
public class VehicleNotFoundException extends RuntimeException {

    private final UUID vehicleId;

    public VehicleNotFoundException(UUID vehicleId) {
        super("Vehicle not found with id: " + vehicleId);
        this.vehicleId = vehicleId;
    }

    public VehicleNotFoundException(String message) {
        super(message);
        this.vehicleId = null;
    }

    public UUID getVehicleId() {
        return vehicleId;
    }
}

