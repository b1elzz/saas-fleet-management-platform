package com.fleet.fleet.domain.repository;

import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Driver aggregate root.
 * Defines the contract for driver persistence operations.
 */
public interface DriverRepository {

    Driver save(Driver driver);

    Optional<Driver> findById(UUID id);

    Optional<Driver> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Driver> findByEmail(String email);

    Optional<Driver> findByEmailAndTenantId(String email, UUID tenantId);

    Optional<Driver> findByDocumentNumber(String documentNumber);

    Optional<Driver> findByDocumentNumberAndTenantId(String documentNumber, UUID tenantId);

    Optional<Driver> findByLicenseNumber(String licenseNumber);

    List<Driver> findAllByTenantId(UUID tenantId);

    List<Driver> findAllByTenantIdAndStatus(UUID tenantId, DriverStatus status);

    List<Driver> findAllByTenantIdAndActive(UUID tenantId, boolean active);

    List<Driver> findAvailableByTenantId(UUID tenantId);

    List<Driver> findByCurrentVehicleId(UUID vehicleId);

    List<Driver> findDriversWithExpiringLicense(UUID tenantId, int daysUntilExpiration);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, DriverStatus status);

    boolean existsByEmail(String email);

    boolean existsByEmailAndTenantId(String email, UUID tenantId);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumberAndTenantId(String documentNumber, UUID tenantId);

    void deleteById(UUID id);

    void deleteByIdAndTenantId(UUID id, UUID tenantId);
}

