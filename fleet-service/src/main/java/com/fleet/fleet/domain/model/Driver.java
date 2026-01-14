package com.fleet.fleet.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Driver Aggregate Root.
 * Represents a driver in the fleet management system.
 */
public class Driver {

    private UUID id;
    private UUID tenantId;
    private String name;
    private String email;
    private String phone;
    private String documentNumber;
    private DriverLicense license;
    private DriverStatus status;
    private UUID currentVehicleId;
    private LocalDate hireDate;
    private Integer totalTrips;
    private Double averageRating;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Driver() {
        this.id = UUID.randomUUID();
        this.status = DriverStatus.AVAILABLE;
        this.totalTrips = 0;
        this.averageRating = 0.0;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Driver(UUID tenantId, String name, String email, String phone, 
                  String documentNumber, DriverLicense license) {
        this();
        setTenantId(tenantId);
        setName(name);
        setEmail(email);
        setPhone(phone);
        setDocumentNumber(documentNumber);
        setLicense(license);
        this.hireDate = LocalDate.now();
    }

    // Domain methods

    public void assignVehicle(Vehicle vehicle) {
        if (!status.canBeAssigned()) {
            throw new IllegalStateException("Driver cannot be assigned in status: " + status);
        }
        if (!canDrive(vehicle.getType())) {
            throw new IllegalStateException("Driver does not have required license category for this vehicle");
        }
        if (license.isExpired()) {
            throw new IllegalStateException("Driver's license has expired");
        }
        this.currentVehicleId = vehicle.getId();
        this.updatedAt = LocalDateTime.now();
    }

    public void startRoute() {
        if (currentVehicleId == null) {
            throw new IllegalStateException("Driver must have an assigned vehicle to start route");
        }
        if (status != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver is not available to start route");
        }
        this.status = DriverStatus.ON_ROUTE;
        this.updatedAt = LocalDateTime.now();
    }

    public void completeRoute(Double rating) {
        if (status != DriverStatus.ON_ROUTE) {
            throw new IllegalStateException("Driver is not on a route");
        }
        this.totalTrips++;
        if (rating != null && rating >= 1.0 && rating <= 5.0) {
            updateRating(rating);
        }
        this.status = DriverStatus.AVAILABLE;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    private void updateRating(Double newRating) {
        if (totalTrips == 1) {
            this.averageRating = newRating;
        } else {
            this.averageRating = ((averageRating * (totalTrips - 1)) + newRating) / totalTrips;
        }
    }

    public void releaseVehicle() {
        this.currentVehicleId = null;
        if (this.status == DriverStatus.ON_ROUTE) {
            this.status = DriverStatus.AVAILABLE;
        }
        this.updatedAt = LocalDateTime.now();
    }

    public void startBreak() {
        if (status == DriverStatus.ON_ROUTE) {
            throw new IllegalStateException("Cannot start break while on route");
        }
        this.status = DriverStatus.ON_BREAK;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void endBreak() {
        if (status != DriverStatus.ON_BREAK) {
            throw new IllegalStateException("Driver is not on break");
        }
        this.status = DriverStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public void goOffDuty() {
        if (status == DriverStatus.ON_ROUTE) {
            throw new IllegalStateException("Cannot go off duty while on route");
        }
        this.status = DriverStatus.OFF_DUTY;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void goOnDuty() {
        if (status != DriverStatus.OFF_DUTY && status != DriverStatus.ON_VACATION) {
            throw new IllegalStateException("Driver is already on duty");
        }
        this.status = DriverStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public void startVacation() {
        if (status == DriverStatus.ON_ROUTE) {
            throw new IllegalStateException("Cannot start vacation while on route");
        }
        this.status = DriverStatus.ON_VACATION;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void suspend() {
        this.status = DriverStatus.SUSPENDED;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void unsuspend() {
        if (status != DriverStatus.SUSPENDED) {
            throw new IllegalStateException("Driver is not suspended");
        }
        this.status = DriverStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.active = false;
        this.status = DriverStatus.INACTIVE;
        this.currentVehicleId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.active = true;
        this.status = DriverStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean canDrive(VehicleType vehicleType) {
        return license != null && license.canDrive(vehicleType);
    }

    public boolean isLicenseExpiringSoon(int days) {
        return license != null && license.isExpiringSoon(days);
    }

    public void updateLicense(DriverLicense newLicense) {
        if (newLicense == null) {
            throw new IllegalArgumentException("License cannot be null");
        }
        this.license = newLicense;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Driver ID cannot be null");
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        this.name = name.trim();
        this.updatedAt = LocalDateTime.now();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }
        this.email = email.trim().toLowerCase();
        this.updatedAt = LocalDateTime.now();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be null or blank");
        }
        this.phone = phone.trim().replaceAll("[^0-9+]", "");
        this.updatedAt = LocalDateTime.now();
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        if (documentNumber == null || documentNumber.isBlank()) {
            throw new IllegalArgumentException("Document number cannot be null or blank");
        }
        this.documentNumber = documentNumber.trim().replaceAll("[^0-9]", "");
        this.updatedAt = LocalDateTime.now();
    }

    public DriverLicense getLicense() {
        return license;
    }

    public void setLicense(DriverLicense license) {
        if (license == null) {
            throw new IllegalArgumentException("License cannot be null");
        }
        this.license = license;
        this.updatedAt = LocalDateTime.now();
    }

    public DriverStatus getStatus() {
        return status;
    }

    public UUID getCurrentVehicleId() {
        return currentVehicleId;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getTotalTrips() {
        return totalTrips;
    }

    public void setTotalTrips(Integer totalTrips) {
        this.totalTrips = totalTrips;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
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
        Driver driver = (Driver) o;
        return Objects.equals(id, driver.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Driver{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", active=" + active +
                '}';
    }
}

