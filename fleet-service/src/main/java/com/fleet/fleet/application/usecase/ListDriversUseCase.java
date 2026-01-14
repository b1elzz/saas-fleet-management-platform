package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.DriverResponse;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverStatus;
import com.fleet.fleet.domain.repository.DriverRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use case for listing drivers with optional filters.
 */
public class ListDriversUseCase {

    private final DriverRepository driverRepository;

    public ListDriversUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<DriverResponse> execute(UUID tenantId, DriverStatus status, Boolean active) {
        List<Driver> drivers;

        if (status != null && active != null) {
            drivers = driverRepository.findAllByTenantId(tenantId).stream()
                .filter(d -> d.getStatus() == status && d.isActive() == active)
                .collect(Collectors.toList());
        } else if (status != null) {
            drivers = driverRepository.findAllByTenantIdAndStatus(tenantId, status);
        } else if (active != null) {
            drivers = driverRepository.findAllByTenantIdAndActive(tenantId, active);
        } else {
            drivers = driverRepository.findAllByTenantId(tenantId);
        }

        return drivers.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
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

