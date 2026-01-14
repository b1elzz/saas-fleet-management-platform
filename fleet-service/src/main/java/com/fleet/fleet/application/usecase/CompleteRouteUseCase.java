package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.CompleteRouteRequest;
import com.fleet.fleet.domain.event.VehicleStatusChangedEvent;
import com.fleet.fleet.domain.exception.DriverNotFoundException;
import com.fleet.fleet.domain.exception.VehicleNotFoundException;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverStatus;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.repository.DriverRepository;
import com.fleet.fleet.domain.repository.VehicleRepository;
import com.fleet.fleet.domain.service.VehicleAssignmentService;

import java.util.UUID;

/**
 * Use case for completing a route.
 */
public class CompleteRouteUseCase {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleAssignmentService assignmentService;
    private final DomainEventPublisher eventPublisher;

    public CompleteRouteUseCase(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleAssignmentService assignmentService,
            DomainEventPublisher eventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.assignmentService = assignmentService;
        this.eventPublisher = eventPublisher;
    }

    public void execute(UUID tenantId, UUID vehicleId, CompleteRouteRequest request) {
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(vehicleId, tenantId)
            .orElseThrow(() -> new VehicleNotFoundException(vehicleId));

        if (vehicle.getCurrentDriverId() == null) {
            throw new IllegalStateException("Vehicle does not have an assigned driver");
        }

        Driver driver = driverRepository.findByIdAndTenantId(vehicle.getCurrentDriverId(), tenantId)
            .orElseThrow(() -> new DriverNotFoundException(vehicle.getCurrentDriverId()));

        VehicleStatus previousStatus = vehicle.getStatus();
        DriverStatus previousDriverStatus = driver.getStatus();

        // Complete route using domain service
        assignmentService.completeRoute(
            vehicle,
            driver,
            request.distanceTraveled(),
            request.driverRating()
        );

        // Save both aggregates
        vehicleRepository.save(vehicle);
        driverRepository.save(driver);

        // Publish domain events
        VehicleStatusChangedEvent vehicleEvent = VehicleStatusChangedEvent.of(
            tenantId,
            vehicle.getId(),
            vehicle.getLicensePlate().getValue(),
            previousStatus,
            vehicle.getStatus(),
            "Route completed"
        );
        eventPublisher.publish(vehicleEvent);
    }

    /**
     * Port for publishing domain events.
     */
    public interface DomainEventPublisher {
        void publish(VehicleStatusChangedEvent event);
    }
}

