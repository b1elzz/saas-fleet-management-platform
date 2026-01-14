package com.fleet.fleet.application.usecase;

import com.fleet.fleet.application.dto.UpdateDriverRequest;
import com.fleet.fleet.application.dto.DriverResponse;
import com.fleet.fleet.domain.exception.DriverNotFoundException;
import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverLicense;
import com.fleet.fleet.domain.repository.DriverRepository;

import java.util.UUID;

/**
 * Use case for updating an existing driver.
 */
public class UpdateDriverUseCase {

    private final DriverRepository driverRepository;

    public UpdateDriverUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public DriverResponse execute(UUID tenantId, UUID driverId, UpdateDriverRequest request) {
        Driver driver = driverRepository.findByIdAndTenantId(driverId, tenantId)
            .orElseThrow(() -> new DriverNotFoundException(driverId));

        // Update fields if provided
        if (request.name() != null) {
            driver.setName(request.name());
        }
        if (request.email() != null) {
            driver.setEmail(request.email());
        }
        if (request.phone() != null) {
            driver.setPhone(request.phone());
        }
        if (request.licenseNumber() != null || request.licenseCategories() != null || request.licenseExpirationDate() != null) {
            DriverLicense currentLicense = driver.getLicense();
            DriverLicense newLicense = DriverLicense.of(
                request.licenseNumber() != null ? request.licenseNumber() : currentLicense.getNumber(),
                request.licenseCategories() != null ? request.licenseCategories() : currentLicense.getCategories(),
                request.licenseExpirationDate() != null ? request.licenseExpirationDate() : currentLicense.getExpirationDate()
            );
            driver.updateLicense(newLicense);
        }

        driver = driverRepository.save(driver);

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

