package com.fleet.fleet.infrastructure.entity;

import com.fleet.fleet.domain.model.DriverLicense;
import com.fleet.fleet.domain.model.DriverStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "drivers", indexes = {
    @Index(name = "idx_driver_email", columnList = "email"),
    @Index(name = "idx_driver_tenant", columnList = "tenant_id"),
    @Index(name = "idx_driver_email_tenant", columnList = "email,tenant_id"),
    @Index(name = "idx_driver_document", columnList = "document_number"),
    @Index(name = "idx_driver_license", columnList = "license_number"),
    @Index(name = "idx_driver_status", columnList = "status"),
    @Index(name = "idx_driver_vehicle", columnList = "current_vehicle_id")
})
public class DriverEntity {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "tenant_id", nullable = false, columnDefinition = "UUID")
    private UUID tenantId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(name = "document_number", nullable = false, length = 14)
    private String documentNumber;

    @Column(name = "license_number", nullable = false, length = 11)
    private String licenseNumber;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "license_categories", nullable = false, columnDefinition = "jsonb")
    private Set<DriverLicense.Category> licenseCategories;

    @Column(name = "license_expiration_date", nullable = false)
    private LocalDate licenseExpirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DriverStatus status;

    @Column(name = "current_vehicle_id", columnDefinition = "UUID")
    private UUID currentVehicleId;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "total_trips", nullable = false)
    private Integer totalTrips;

    @Column(name = "average_rating", nullable = false, precision = 3, scale = 2)
    private Double averageRating;

    @Column(nullable = false)
    private Boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DriverEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public Set<DriverLicense.Category> getLicenseCategories() {
        return licenseCategories;
    }

    public void setLicenseCategories(Set<DriverLicense.Category> licenseCategories) {
        this.licenseCategories = licenseCategories;
    }

    public LocalDate getLicenseExpirationDate() {
        return licenseExpirationDate;
    }

    public void setLicenseExpirationDate(LocalDate licenseExpirationDate) {
        this.licenseExpirationDate = licenseExpirationDate;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }

    public UUID getCurrentVehicleId() {
        return currentVehicleId;
    }

    public void setCurrentVehicleId(UUID currentVehicleId) {
        this.currentVehicleId = currentVehicleId;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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
}

