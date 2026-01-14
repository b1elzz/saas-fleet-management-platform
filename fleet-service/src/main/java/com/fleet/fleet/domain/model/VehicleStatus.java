package com.fleet.fleet.domain.model;

/**
 * Enum representing the possible statuses of a vehicle.
 */
public enum VehicleStatus {
    
    AVAILABLE("Available for assignment"),
    IN_USE("Currently in use on a route"),
    MAINTENANCE("Under maintenance"),
    OUT_OF_SERVICE("Out of service"),
    RESERVED("Reserved for future assignment");

    private final String description;

    VehicleStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canBeAssigned() {
        return this == AVAILABLE;
    }

    public boolean isOperational() {
        return this == AVAILABLE || this == IN_USE || this == RESERVED;
    }
}

