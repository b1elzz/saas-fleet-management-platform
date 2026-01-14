package com.fleet.fleet.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO for completing a route.
 */
public record CompleteRouteRequest(
    @NotNull(message = "Distance traveled is required")
    @DecimalMin(value = "0", message = "Distance traveled cannot be negative")
    BigDecimal distanceTraveled,

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    Double driverRating
) {}

