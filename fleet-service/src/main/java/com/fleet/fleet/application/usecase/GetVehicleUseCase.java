package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.VehicleResponse;
import com.fleet.fleet.domain.exception.VehicleNotFoundException;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.util.UUID;

/**
 * Use case for retrieving a vehicle by ID.
 */
public class GetVehicleUseCase {

    private final VehicleRepository vehicleRepository;

    public GetVehicleUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleResponse execute(UUID tenantId, UUID vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(vehicleId, tenantId)
            .orElseThrow(() -> new VehicleNotFoundException(vehicleId));

        return toResponse(vehicle);
    }

    private VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
            vehicle.getId(),
            vehicle.getTenantId(),
            vehicle.getLicensePlate().getValue(),
            vehicle.getLicensePlate().getFormatted(),
            vehicle.getBrand(),
            vehicle.getModel(),
            vehicle.getYear(),
            vehicle.getType(),
            vehicle.getType().getDisplayName(),
            vehicle.getStatus(),
            vehicle.getStatus().getDescription(),
            vehicle.getCurrentMileage(),
            vehicle.getFuelConsumptionPerKm(),
            vehicle.getLastMaintenanceDate(),
            vehicle.getNextMaintenanceDate(),
            vehicle.getCurrentDriverId(),
            vehicle.needsMaintenance(),
            vehicle.isActive(),
            vehicle.getCreatedAt(),
            vehicle.getUpdatedAt()
        );
    }
}

