package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for vehicle response.
 */
public record VehicleResponse(
    UUID id,
    UUID tenantId,
    String licensePlate,
    String licensePlateFormatted,
    String brand,
    String model,
    Integer year,
    VehicleType type,
    String typeDisplayName,
    VehicleStatus status,
    String statusDescription,
    BigDecimal currentMileage,
    BigDecimal fuelConsumptionPerKm,
    LocalDate lastMaintenanceDate,
    LocalDate nextMaintenanceDate,
    UUID currentDriverId,
    boolean needsMaintenance,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

