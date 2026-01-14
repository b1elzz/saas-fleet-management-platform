package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.VehicleAvailabilityResponse;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use case for getting vehicle availability information.
 */
public class GetVehicleAvailabilityUseCase {

    private final VehicleRepository vehicleRepository;

    public GetVehicleAvailabilityUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleAvailabilityResponse execute(UUID tenantId) {
        List<Vehicle> vehicles = vehicleRepository.findAllByTenantId(tenantId);

        long totalVehicles = vehicles.size();
        long availableVehicles = vehicles.stream()
            .filter(v -> v.getStatus() == VehicleStatus.AVAILABLE)
            .count();
        long inUseVehicles = vehicles.stream()
            .filter(v -> v.getStatus() == VehicleStatus.IN_USE)
            .count();
        long maintenanceVehicles = vehicles.stream()
            .filter(v -> v.getStatus() == VehicleStatus.MAINTENANCE)
            .count();
        long outOfServiceVehicles = vehicles.stream()
            .filter(v -> v.getStatus() == VehicleStatus.OUT_OF_SERVICE)
            .count();

        // Count by status
        Map<VehicleStatus, Long> statusCounts = vehicles.stream()
            .collect(Collectors.groupingBy(Vehicle::getStatus, Collectors.counting()));

        List<VehicleAvailabilityResponse.VehicleStatusCount> statusCountList = statusCounts.entrySet().stream()
            .map(entry -> new VehicleAvailabilityResponse.VehicleStatusCount(
                entry.getKey(),
                entry.getKey().getDescription(),
                entry.getValue()
            ))
            .collect(Collectors.toList());

        return new VehicleAvailabilityResponse(
            tenantId,
            totalVehicles,
            availableVehicles,
            inUseVehicles,
            maintenanceVehicles,
            outOfServiceVehicles,
            statusCountList
        );
    }
}

