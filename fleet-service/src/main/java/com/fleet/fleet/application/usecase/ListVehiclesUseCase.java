package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.VehicleResponse;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use case for listing vehicles with optional filters.
 */
public class ListVehiclesUseCase {

    private final VehicleRepository vehicleRepository;

    public ListVehiclesUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<VehicleResponse> execute(UUID tenantId, VehicleStatus status, VehicleType type, Boolean active) {
        List<Vehicle> vehicles;

        if (status != null && type != null) {
            vehicles = vehicleRepository.findAllByTenantId(tenantId).stream()
                .filter(v -> v.getStatus() == status && v.getType() == type)
                .filter(v -> active == null || v.isActive() == active)
                .collect(Collectors.toList());
        } else if (status != null) {
            vehicles = vehicleRepository.findAllByTenantIdAndStatus(tenantId, status).stream()
                .filter(v -> active == null || v.isActive() == active)
                .collect(Collectors.toList());
        } else if (type != null) {
            vehicles = vehicleRepository.findAllByTenantIdAndType(tenantId, type).stream()
                .filter(v -> active == null || v.isActive() == active)
                .collect(Collectors.toList());
        } else if (active != null) {
            vehicles = vehicleRepository.findAllByTenantIdAndActive(tenantId, active);
        } else {
            vehicles = vehicleRepository.findAllByTenantId(tenantId);
        }

        return vehicles.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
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

