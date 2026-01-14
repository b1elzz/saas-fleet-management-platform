package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverLicense;
import com.fleet.fleet.infrastructure.entity.DriverEntity;
import org.springframework.stereotype.Component;

@Component
public class DriverEntityMapper {

    public DriverEntity toEntity(Driver driver) {
        if (driver == null) {
            return null;
        }

        DriverEntity entity = new DriverEntity();
        entity.setId(driver.getId());
        entity.setTenantId(driver.getTenantId());
        entity.setName(driver.getName());
        entity.setEmail(driver.getEmail());
        entity.setPhone(driver.getPhone());
        entity.setDocumentNumber(driver.getDocumentNumber());
        entity.setLicenseNumber(driver.getLicense().getNumber());
        entity.setLicenseCategories(driver.getLicense().getCategories());
        entity.setLicenseExpirationDate(driver.getLicense().getExpirationDate());
        entity.setStatus(driver.getStatus());
        entity.setCurrentVehicleId(driver.getCurrentVehicleId());
        entity.setHireDate(driver.getHireDate());
        entity.setTotalTrips(driver.getTotalTrips());
        entity.setAverageRating(driver.getAverageRating());
        entity.setActive(driver.isActive());
        entity.setCreatedAt(driver.getCreatedAt());
        entity.setUpdatedAt(driver.getUpdatedAt());

        return entity;
    }

    public Driver toDomain(DriverEntity entity) {
        if (entity == null) {
            return null;
        }

        DriverLicense license = DriverLicense.fromExisting(
            entity.getLicenseNumber(),
            entity.getLicenseCategories(),
            entity.getLicenseExpirationDate()
        );

        Driver driver = new Driver(
            entity.getTenantId(),
            entity.getName(),
            entity.getEmail(),
            entity.getPhone(),
            entity.getDocumentNumber(),
            license
        );

        driver.setId(entity.getId());
        driver.setHireDate(entity.getHireDate());
        driver.setTotalTrips(entity.getTotalTrips());
        driver.setAverageRating(entity.getAverageRating());
        driver.setCreatedAt(entity.getCreatedAt());
        driver.setUpdatedAt(entity.getUpdatedAt());

        // Restore status using reflection (status is private and has no setter)
        try {
            java.lang.reflect.Field statusField = Driver.class.getDeclaredField("status");
            statusField.setAccessible(true);
            statusField.set(driver, entity.getStatus());
        } catch (Exception e) {
            throw new RuntimeException("Failed to restore driver status", e);
        }

        // Restore current vehicle ID
        try {
            java.lang.reflect.Field vehicleField = Driver.class.getDeclaredField("currentVehicleId");
            vehicleField.setAccessible(true);
            vehicleField.set(driver, entity.getCurrentVehicleId());
        } catch (Exception e) {
            // Current vehicle ID will be set through domain methods
        }

        // Restore active state
        try {
            java.lang.reflect.Field activeField = Driver.class.getDeclaredField("active");
            activeField.setAccessible(true);
            activeField.set(driver, entity.getActive());
        } catch (Exception e) {
            if (!entity.getActive()) {
                driver.deactivate();
            }
        }

        return driver;
    }
}

