package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.DriverResponse;
import com.fleet.fleet.domain.exception.DriverNotFoundException;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.repository.DriverRepository;

import java.util.UUID;

/**
 * Use case for retrieving a driver by ID.
 */
public class GetDriverUseCase {

    private final DriverRepository driverRepository;

    public GetDriverUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public DriverResponse execute(UUID tenantId, UUID driverId) {
        Driver driver = driverRepository.findByIdAndTenantId(driverId, tenantId)
            .orElseThrow(() -> new DriverNotFoundException(driverId));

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
}

