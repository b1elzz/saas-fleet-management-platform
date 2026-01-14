package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.DriverLicense;
import com.fleet.fleet.domain.model.DriverStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * DTO for driver response.
 */
public record DriverResponse(
    UUID id,
    UUID tenantId,
    String name,
    String email,
    String phone,
    String documentNumber,
    String licenseNumber,
    Set<DriverLicense.Category> licenseCategories,
    LocalDate licenseExpirationDate,
    boolean licenseExpired,
    DriverStatus status,
    String statusDescription,
    UUID currentVehicleId,
    LocalDate hireDate,
    Integer totalTrips,
    Double averageRating,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

