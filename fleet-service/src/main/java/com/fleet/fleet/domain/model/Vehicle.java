package com.fleet.fleet.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Vehicle Aggregate Root.
 * Represents a vehicle in the fleet management system.
 */
public class Vehicle {

    private UUID id;
    private UUID tenantId;
    private LicensePlate licensePlate;
    private String brand;
    private String model;
    private Integer year;
    private VehicleType type;
    private VehicleStatus status;
    private BigDecimal currentMileage;
    private BigDecimal fuelConsumptionPerKm;
    private LocalDate lastMaintenanceDate;
    private LocalDate nextMaintenanceDate;
    private UUID currentDriverId;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Vehicle() {
        this.id = UUID.randomUUID();
        this.status = VehicleStatus.AVAILABLE;
        this.currentMileage = BigDecimal.ZERO;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Vehicle(UUID tenantId, LicensePlate licensePlate, String brand, String model, 
                   Integer year, VehicleType type, BigDecimal fuelConsumptionPerKm) {
        this();
        setTenantId(tenantId);
        setLicensePlate(licensePlate);
        setBrand(brand);
        setModel(model);
        setYear(year);
        setType(type);
        setFuelConsumptionPerKm(fuelConsumptionPerKm);
    }

    // Domain methods

    public void assignDriver(UUID driverId) {
        if (!status.canBeAssigned()) {
            throw new IllegalStateException("Vehicle cannot be assigned in status: " + status);
        }
        this.currentDriverId = driverId;
        this.status = VehicleStatus.RESERVED;
        this.updatedAt = LocalDateTime.now();
    }

    public void startRoute() {
        if (status != VehicleStatus.RESERVED && status != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle cannot start route in status: " + status);
        }
        if (currentDriverId == null) {
            throw new IllegalStateException("Vehicle must have an assigned driver to start route");
        }
        this.status = VehicleStatus.IN_USE;
        this.updatedAt = LocalDateTime.now();
    }

    public void completeRoute(BigDecimal distanceTraveled) {
        if (status != VehicleStatus.IN_USE) {
            throw new IllegalStateException("Vehicle is not in use");
        }
        if (distanceTraveled == null || distanceTraveled.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Distance traveled must be positive");
        }
        this.currentMileage = this.currentMileage.add(distanceTraveled);
        this.status = VehicleStatus.AVAILABLE;
        this.currentDriverId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void releaseDriver() {
        this.currentDriverId = null;
        if (this.status == VehicleStatus.RESERVED) {
            this.status = VehicleStatus.AVAILABLE;
        }
        this.updatedAt = LocalDateTime.now();
    }

    public void sendToMaintenance() {
        if (status == VehicleStatus.IN_USE) {
            throw new IllegalStateException("Cannot send vehicle to maintenance while in use");
        }
        this.status = VehicleStatus.MAINTENANCE;
        this.currentDriverId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void completeMaintenance() {
        if (status != VehicleStatus.MAINTENANCE) {
            throw new IllegalStateException("Vehicle is not in maintenance");
        }
        this.status = VehicleStatus.AVAILABLE;
        this.lastMaintenanceDate = LocalDate.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void scheduleNextMaintenance(LocalDate date) {
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Next maintenance date must be in the future");
        }
        this.nextMaintenanceDate = date;
        this.updatedAt = LocalDateTime.now();
    }

    public void setOutOfService() {
        this.status = VehicleStatus.OUT_OF_SERVICE;
        this.currentDriverId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void reactivate() {
        if (status != VehicleStatus.OUT_OF_SERVICE) {
            throw new IllegalStateException("Only out of service vehicles can be reactivated");
        }
        this.status = VehicleStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.active = false;
        this.status = VehicleStatus.OUT_OF_SERVICE;
        this.currentDriverId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.active = true;
        this.status = VehicleStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean needsMaintenance() {
        return nextMaintenanceDate != null && !LocalDate.now().isBefore(nextMaintenanceDate);
    }

    public boolean isMaintenanceSoon(int days) {
        return nextMaintenanceDate != null && 
               LocalDate.now().plusDays(days).isAfter(nextMaintenanceDate);
    }

    public BigDecimal calculateFuelCost(BigDecimal distance, BigDecimal fuelPrice) {
        return distance.multiply(fuelConsumptionPerKm).multiply(fuelPrice);
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Vehicle ID cannot be null");
        }
        this.id = id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    private void setTenantId(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        this.tenantId = tenantId;
    }

    public LicensePlate getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(LicensePlate licensePlate) {
        if (licensePlate == null) {
            throw new IllegalArgumentException("License plate cannot be null");
        }
        this.licensePlate = licensePlate;
        this.updatedAt = LocalDateTime.now();
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be null or blank");
        }
        this.brand = brand.trim();
        this.updatedAt = LocalDateTime.now();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Model cannot be null or blank");
        }
        this.model = model.trim();
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        if (year == null || year < 1900 || year > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("Invalid vehicle year");
        }
        this.year = year;
        this.updatedAt = LocalDateTime.now();
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null");
        }
        this.type = type;
        this.updatedAt = LocalDateTime.now();
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public BigDecimal getCurrentMileage() {
        return currentMileage;
    }

    public void setCurrentMileage(BigDecimal currentMileage) {
        if (currentMileage == null || currentMileage.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Mileage cannot be negative");
        }
        this.currentMileage = currentMileage;
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getFuelConsumptionPerKm() {
        return fuelConsumptionPerKm;
    }

    public void setFuelConsumptionPerKm(BigDecimal fuelConsumptionPerKm) {
        if (fuelConsumptionPerKm == null || fuelConsumptionPerKm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Fuel consumption must be positive");
        }
        this.fuelConsumptionPerKm = fuelConsumptionPerKm;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDate getLastMaintenanceDate() {
        return lastMaintenanceDate;
    }

    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) {
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDate getNextMaintenanceDate() {
        return nextMaintenanceDate;
    }

    public UUID getCurrentDriverId() {
        return currentDriverId;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return Objects.equals(id, vehicle.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id=" + id +
                ", licensePlate=" + licensePlate +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", type=" + type +
                ", status=" + status +
                '}';
    }
}

