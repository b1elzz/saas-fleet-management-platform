package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;
import com.fleet.fleet.infrastructure.entity.VehicleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleJpaRepository extends JpaRepository<VehicleEntity, UUID> {

    Optional<VehicleEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<VehicleEntity> findByLicensePlate(String licensePlate);

    Optional<VehicleEntity> findByLicensePlateAndTenantId(String licensePlate, UUID tenantId);

    List<VehicleEntity> findAllByTenantId(UUID tenantId);

    List<VehicleEntity> findAllByTenantIdAndStatus(UUID tenantId, VehicleStatus status);

    List<VehicleEntity> findAllByTenantIdAndType(UUID tenantId, VehicleType type);

    List<VehicleEntity> findAllByTenantIdAndActive(UUID tenantId, boolean active);

    @Query("SELECT v FROM VehicleEntity v WHERE v.tenantId = :tenantId AND v.status = 'AVAILABLE'")
    List<VehicleEntity> findAvailableByTenantId(@Param("tenantId") UUID tenantId);

    List<VehicleEntity> findByCurrentDriverId(UUID driverId);

    @Query("SELECT v FROM VehicleEntity v WHERE v.tenantId = :tenantId " +
           "AND (v.nextMaintenanceDate IS NOT NULL AND v.nextMaintenanceDate <= :date)")
    List<VehicleEntity> findVehiclesNeedingMaintenance(@Param("tenantId") UUID tenantId, 
                                                         @Param("date") LocalDate date);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, VehicleStatus status);

    boolean existsByLicensePlate(String licensePlate);

    boolean existsByLicensePlateAndTenantId(String licensePlate, UUID tenantId);

    void deleteByIdAndTenantId(UUID id, UUID tenantId);
}

