package com.fleet.fleet.application.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for starting a route.
 */
public record StartRouteRequest(
    @NotNull(message = "Vehicle ID is required")
    UUID vehicleId,

    @NotNull(message = "Driver ID is required")
    UUID driverId
) {}

