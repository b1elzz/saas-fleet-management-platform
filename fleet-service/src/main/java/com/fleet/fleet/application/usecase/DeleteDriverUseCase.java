package com.fleet.fleet.application.usecase;

import com.fleet.fleet.domain.exception.DriverNotFoundException;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.repository.DriverRepository;

import java.util.UUID;

/**
 * Use case for deleting a driver.
 */
public class DeleteDriverUseCase {

    private final DriverRepository driverRepository;

    public DeleteDriverUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public void execute(UUID tenantId, UUID driverId) {
        Driver driver = driverRepository.findByIdAndTenantId(driverId, tenantId)
            .orElseThrow(() -> new DriverNotFoundException(driverId));

        if (driver.getStatus().equals(com.fleet.fleet.domain.model.DriverStatus.ON_ROUTE)) {
            throw new DriverOnRouteException("Cannot delete driver that is currently on route");
        }

        driverRepository.deleteByIdAndTenantId(driverId, tenantId);
    }

    public static class DriverOnRouteException extends RuntimeException {
        public DriverOnRouteException(String message) {
            super(message);
        }
    }
}

