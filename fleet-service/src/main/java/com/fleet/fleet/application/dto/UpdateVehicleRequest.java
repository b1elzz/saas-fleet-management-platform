package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.VehicleType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO for updating an existing vehicle.
 */
public record UpdateVehicleRequest(
    @Size(max = 50, message = "Brand must be at most 50 characters")
    String brand,

    @Size(max = 50, message = "Model must be at most 50 characters")
    String model,

    @Min(value = 1900, message = "Year must be at least 1900")
    Integer year,

    VehicleType type,

    @DecimalMin(value = "0.01", message = "Fuel consumption must be positive")
    BigDecimal fuelConsumptionPerKm,

    @DecimalMin(value = "0", message = "Current mileage cannot be negative")
    BigDecimal currentMileage
) {}

