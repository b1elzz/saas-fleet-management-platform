package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.UpdateVehicleRequest;
import com.fleet.fleet.application.dto.VehicleResponse;
import com.fleet.fleet.domain.exception.VehicleNotFoundException;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.util.UUID;

/**
 * Use case for updating an existing vehicle.
 */
public class UpdateVehicleUseCase {

    private final VehicleRepository vehicleRepository;

    public UpdateVehicleUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleResponse execute(UUID tenantId, UUID vehicleId, UpdateVehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(vehicleId, tenantId)
            .orElseThrow(() -> new VehicleNotFoundException(vehicleId));

        // Update fields if provided
        if (request.brand() != null) {
            vehicle.setBrand(request.brand());
        }
        if (request.model() != null) {
            vehicle.setModel(request.model());
        }
        if (request.year() != null) {
            vehicle.setYear(request.year());
        }
        if (request.type() != null) {
            vehicle.setType(request.type());
        }
        if (request.fuelConsumptionPerKm() != null) {
            vehicle.setFuelConsumptionPerKm(request.fuelConsumptionPerKm());
        }
        if (request.currentMileage() != null) {
            vehicle.setCurrentMileage(request.currentMileage());
        }

        vehicle = vehicleRepository.save(vehicle);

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

