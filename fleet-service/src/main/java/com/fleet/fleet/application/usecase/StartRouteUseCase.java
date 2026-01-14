package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.StartRouteRequest;
import com.fleet.fleet.domain.event.VehicleStatusChangedEvent;
import com.fleet.fleet.domain.exception.DriverNotFoundException;
import com.fleet.fleet.domain.exception.VehicleNotFoundException;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.repository.DriverRepository;
import com.fleet.fleet.domain.repository.VehicleRepository;
import com.fleet.fleet.domain.service.VehicleAssignmentService;

import java.util.UUID;

/**
 * Use case for starting a route.
 */
public class StartRouteUseCase {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleAssignmentService assignmentService;
    private final DomainEventPublisher eventPublisher;

    public StartRouteUseCase(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleAssignmentService assignmentService,
            DomainEventPublisher eventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.assignmentService = assignmentService;
        this.eventPublisher = eventPublisher;
    }

    public void execute(UUID tenantId, StartRouteRequest request) {
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(request.vehicleId(), tenantId)
            .orElseThrow(() -> new VehicleNotFoundException(request.vehicleId()));

        Driver driver = driverRepository.findByIdAndTenantId(request.driverId(), tenantId)
            .orElseThrow(() -> new DriverNotFoundException(request.driverId()));

        VehicleStatus previousStatus = vehicle.getStatus();

        // Start route using domain service
        assignmentService.startRoute(vehicle, driver);

        // Save both aggregates
        vehicleRepository.save(vehicle);
        driverRepository.save(driver);

        // Publish domain event
        VehicleStatusChangedEvent event = VehicleStatusChangedEvent.of(
            tenantId,
            vehicle.getId(),
            vehicle.getLicensePlate().getValue(),
            previousStatus,
            vehicle.getStatus(),
            "Route started"
        );
        eventPublisher.publish(event);
    }

    /**
     * Port for publishing domain events.
     */
    public interface DomainEventPublisher {
        void publish(VehicleStatusChangedEvent event);
    }
}

