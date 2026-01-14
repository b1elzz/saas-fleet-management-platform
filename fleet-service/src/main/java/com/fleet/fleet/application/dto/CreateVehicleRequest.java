package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.VehicleType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO for creating a new vehicle.
 */
public record CreateVehicleRequest(
    @NotBlank(message = "License plate is required")
    @Size(min = 7, max = 8, message = "License plate must be 7-8 characters")
    String licensePlate,

    @NotBlank(message = "Brand is required")
    @Size(max = 50, message = "Brand must be at most 50 characters")
    String brand,

    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model must be at most 50 characters")
    String model,

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be at least 1900")
    Integer year,

    @NotNull(message = "Vehicle type is required")
    VehicleType type,

    @NotNull(message = "Fuel consumption is required")
    @DecimalMin(value = "0.01", message = "Fuel consumption must be positive")
    BigDecimal fuelConsumptionPerKm,

    @DecimalMin(value = "0", message = "Current mileage cannot be negative")
    BigDecimal currentMileage
) {}

