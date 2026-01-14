package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.LicensePlate;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.infrastructure.entity.VehicleEntity;
import org.springframework.stereotype.Component;

@Component
public class VehicleEntityMapper {

    public VehicleEntity toEntity(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        VehicleEntity entity = new VehicleEntity();
        entity.setId(vehicle.getId());
        entity.setTenantId(vehicle.getTenantId());
        entity.setLicensePlate(vehicle.getLicensePlate().getValue());
        entity.setBrand(vehicle.getBrand());
        entity.setModel(vehicle.getModel());
        entity.setYear(vehicle.getYear());
        entity.setType(vehicle.getType());
        entity.setStatus(vehicle.getStatus());
        entity.setCurrentMileage(vehicle.getCurrentMileage());
        entity.setFuelConsumptionPerKm(vehicle.getFuelConsumptionPerKm());
        entity.setLastMaintenanceDate(vehicle.getLastMaintenanceDate());
        entity.setNextMaintenanceDate(vehicle.getNextMaintenanceDate());
        entity.setCurrentDriverId(vehicle.getCurrentDriverId());
        entity.setActive(vehicle.isActive());
        entity.setCreatedAt(vehicle.getCreatedAt());
        entity.setUpdatedAt(vehicle.getUpdatedAt());

        return entity;
    }

    public Vehicle toDomain(VehicleEntity entity) {
        if (entity == null) {
            return null;
        }

        Vehicle vehicle = new Vehicle(
            entity.getTenantId(),
            LicensePlate.fromExisting(entity.getLicensePlate()),
            entity.getBrand(),
            entity.getModel(),
            entity.getYear(),
            entity.getType(),
            entity.getFuelConsumptionPerKm()
        );

        vehicle.setId(entity.getId());
        vehicle.setCurrentMileage(entity.getCurrentMileage());
        vehicle.setLastMaintenanceDate(entity.getLastMaintenanceDate());
        vehicle.setNextMaintenanceDate(entity.getNextMaintenanceDate());
        vehicle.setCurrentDriverId(entity.getCurrentDriverId());
        vehicle.setCreatedAt(entity.getCreatedAt());
        vehicle.setUpdatedAt(entity.getUpdatedAt());

        // Restore status using reflection (status is private and has no setter)
        try {
            java.lang.reflect.Field statusField = Vehicle.class.getDeclaredField("status");
            statusField.setAccessible(true);
            statusField.set(vehicle, entity.getStatus());
        } catch (Exception e) {
            throw new RuntimeException("Failed to restore vehicle status", e);
        }

        // Restore active state
        try {
            java.lang.reflect.Field activeField = Vehicle.class.getDeclaredField("active");
            activeField.setAccessible(true);
            activeField.set(vehicle, entity.getActive());
        } catch (Exception e) {
            if (!entity.getActive()) {
                vehicle.deactivate();
            }
        }

        return vehicle;
    }
}

