package com.fleet.fleet.application.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for assigning a vehicle to a driver.
 */
public record AssignVehicleRequest(
    @NotNull(message = "Driver ID is required")
    UUID driverId,

    @NotNull(message = "Vehicle ID is required")
    UUID vehicleId
) {}

