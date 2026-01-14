package com.fleet.fleet.domain.model;

/**
 * Enum representing the possible statuses of a driver.
 */
public enum DriverStatus {
    
    AVAILABLE("Available for assignment"),
    ON_ROUTE("Currently on a route"),
    ON_BREAK("On break"),
    OFF_DUTY("Off duty"),
    ON_VACATION("On vacation"),
    SUSPENDED("Suspended"),
    INACTIVE("Inactive");

    private final String description;

    DriverStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canBeAssigned() {
        return this == AVAILABLE;
    }

    public boolean isActive() {
        return this != INACTIVE && this != SUSPENDED;
    }
}

