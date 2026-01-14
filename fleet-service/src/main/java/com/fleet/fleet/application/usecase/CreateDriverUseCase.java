package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.CreateDriverRequest;
import com.fleet.fleet.application.dto.DriverResponse;
import com.fleet.fleet.domain.event.DriverCreatedEvent;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverLicense;
import com.fleet.fleet.domain.repository.DriverRepository;

import java.util.UUID;

/**
 * Use case for creating a new driver.
 */
public class CreateDriverUseCase {

    private final DriverRepository driverRepository;
    private final DomainEventPublisher eventPublisher;

    public CreateDriverUseCase(
            DriverRepository driverRepository,
            DomainEventPublisher eventPublisher) {
        this.driverRepository = driverRepository;
        this.eventPublisher = eventPublisher;
    }

    public DriverResponse execute(UUID tenantId, CreateDriverRequest request) {
        // Validate email doesn't exist
        if (driverRepository.existsByEmailAndTenantId(request.email(), tenantId)) {
            throw new DriverAlreadyExistsException(
                "Driver with email " + request.email() + " already exists"
            );
        }

        // Validate document doesn't exist
        if (driverRepository.existsByDocumentNumberAndTenantId(request.documentNumber(), tenantId)) {
            throw new DriverAlreadyExistsException(
                "Driver with document " + request.documentNumber() + " already exists"
            );
        }

        // Create driver license
        DriverLicense license = DriverLicense.of(
            request.licenseNumber(),
            request.licenseCategories(),
            request.licenseExpirationDate()
        );

        // Create driver
        Driver driver = new Driver(
            tenantId,
            request.name(),
            request.email(),
            request.phone(),
            request.documentNumber(),
            license
        );

        driver = driverRepository.save(driver);

        // Publish domain event
        DriverCreatedEvent event = DriverCreatedEvent.of(
            tenantId,
            driver.getId(),
            driver.getName(),
            driver.getEmail(),
            driver.getStatus()
        );
        eventPublisher.publish(event);

        return toResponse(driver);
    }

    private DriverResponse toResponse(Driver driver) {
        return new DriverResponse(
            driver.getId(),
            driver.getTenantId(),
            driver.getName(),
            driver.getEmail(),
            driver.getPhone(),
            driver.getDocumentNumber(),
            driver.getLicense().getNumber(),
            driver.getLicense().getCategories(),
            driver.getLicense().getExpirationDate(),
            driver.getLicense().isExpired(),
            driver.getStatus(),
            driver.getStatus().getDescription(),
            driver.getCurrentVehicleId(),
            driver.getHireDate(),
            driver.getTotalTrips(),
            driver.getAverageRating(),
            driver.isActive(),
            driver.getCreatedAt(),
            driver.getUpdatedAt()
        );
    }

    public static class DriverAlreadyExistsException extends RuntimeException {
        public DriverAlreadyExistsException(String message) {
            super(message);
        }
    }

    /**
     * Port for publishing domain events.
     */
    public interface DomainEventPublisher {
        void publish(DriverCreatedEvent event);
    }
}

