package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.CreateVehicleRequest;
import com.fleet.fleet.application.dto.VehicleResponse;
import com.fleet.fleet.domain.event.VehicleCreatedEvent;
import com.fleet.fleet.domain.model.LicensePlate;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.repository.VehicleRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Use case for creating a new vehicle.
 */
public class CreateVehicleUseCase {

    private final VehicleRepository vehicleRepository;
    private final DomainEventPublisher eventPublisher;

    public CreateVehicleUseCase(
            VehicleRepository vehicleRepository,
            DomainEventPublisher eventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.eventPublisher = eventPublisher;
    }

    public VehicleResponse execute(UUID tenantId, CreateVehicleRequest request) {
        // Validate license plate doesn't exist
        LicensePlate licensePlate = LicensePlate.of(request.licensePlate());
        if (vehicleRepository.existsByLicensePlateAndTenantId(licensePlate, tenantId)) {
            throw new VehicleAlreadyExistsException(
                "Vehicle with license plate " + request.licensePlate() + " already exists"
            );
        }

        // Create vehicle
        BigDecimal initialMileage = request.currentMileage() != null 
            ? request.currentMileage() 
            : BigDecimal.ZERO;

        Vehicle vehicle = new Vehicle(
            tenantId,
            licensePlate,
            request.brand(),
            request.model(),
            request.year(),
            request.type(),
            request.fuelConsumptionPerKm()
        );

        if (initialMileage.compareTo(BigDecimal.ZERO) > 0) {
            vehicle.setCurrentMileage(initialMileage);
        }

        vehicle = vehicleRepository.save(vehicle);

        // Publish domain event
        VehicleCreatedEvent event = VehicleCreatedEvent.of(
            tenantId,
            vehicle.getId(),
            vehicle.getLicensePlate().getValue(),
            vehicle.getBrand(),
            vehicle.getModel(),
            vehicle.getType(),
            vehicle.getStatus()
        );
        eventPublisher.publish(event);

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

    public static class VehicleAlreadyExistsException extends RuntimeException {
        public VehicleAlreadyExistsException(String message) {
            super(message);
        }
    }

    /**
     * Port for publishing domain events.
     */
    public interface DomainEventPublisher {
        void publish(VehicleCreatedEvent event);
    }
}

