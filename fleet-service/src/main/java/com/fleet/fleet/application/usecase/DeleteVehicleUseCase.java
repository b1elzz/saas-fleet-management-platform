package com.fleet.fleet.application.usecase;

import com.fleet.fleet.domain.exception.VehicleNotFoundException;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.util.UUID;

/**
 * Use case for deleting a vehicle.
 */
public class DeleteVehicleUseCase {

    private final VehicleRepository vehicleRepository;

    public DeleteVehicleUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public void execute(UUID tenantId, UUID vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(vehicleId, tenantId)
            .orElseThrow(() -> new VehicleNotFoundException(vehicleId));

        if (vehicle.getStatus().equals(com.fleet.fleet.domain.model.VehicleStatus.IN_USE)) {
            throw new VehicleInUseException("Cannot delete vehicle that is currently in use");
        }

        vehicleRepository.deleteByIdAndTenantId(vehicleId, tenantId);
    }

    public static class VehicleInUseException extends RuntimeException {
        public VehicleInUseException(String message) {
            super(message);
        }
    }
}

