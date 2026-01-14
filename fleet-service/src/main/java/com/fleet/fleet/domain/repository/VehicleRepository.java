package com.fleet.fleet.domain.repository;

import com.fleet.fleet.domain.model.LicensePlate;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Vehicle aggregate root.
 * Defines the contract for vehicle persistence operations.
 */
public interface VehicleRepository {

    Vehicle save(Vehicle vehicle);

    Optional<Vehicle> findById(UUID id);

    Optional<Vehicle> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Vehicle> findByLicensePlate(LicensePlate licensePlate);

    Optional<Vehicle> findByLicensePlateAndTenantId(LicensePlate licensePlate, UUID tenantId);

    List<Vehicle> findAllByTenantId(UUID tenantId);

    List<Vehicle> findAllByTenantIdAndStatus(UUID tenantId, VehicleStatus status);

    List<Vehicle> findAllByTenantIdAndType(UUID tenantId, VehicleType type);

    List<Vehicle> findAllByTenantIdAndActive(UUID tenantId, boolean active);

    List<Vehicle> findAvailableByTenantId(UUID tenantId);

    List<Vehicle> findByCurrentDriverId(UUID driverId);

    List<Vehicle> findVehiclesNeedingMaintenance(UUID tenantId);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, VehicleStatus status);

    boolean existsByLicensePlate(LicensePlate licensePlate);

    boolean existsByLicensePlateAndTenantId(LicensePlate licensePlate, UUID tenantId);

    void deleteById(UUID id);

    void deleteByIdAndTenantId(UUID id, UUID tenantId);
}

