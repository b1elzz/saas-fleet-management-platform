package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.VehicleStatus;

import java.util.List;
import java.util.UUID;

/**
 * DTO for vehicle availability information.
 */
public record VehicleAvailabilityResponse(
    UUID tenantId,
    long totalVehicles,
    long availableVehicles,
    long inUseVehicles,
    long maintenanceVehicles,
    long outOfServiceVehicles,
    List<VehicleStatusCount> statusCounts
) {
    public record VehicleStatusCount(
        VehicleStatus status,
        String statusDescription,
        long count
    ) {}
}

