package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.DriverStatus;
import com.fleet.fleet.infrastructure.entity.DriverEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverJpaRepository extends JpaRepository<DriverEntity, UUID> {

    Optional<DriverEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<DriverEntity> findByEmail(String email);

    Optional<DriverEntity> findByEmailAndTenantId(String email, UUID tenantId);

    Optional<DriverEntity> findByDocumentNumber(String documentNumber);

    Optional<DriverEntity> findByDocumentNumberAndTenantId(String documentNumber, UUID tenantId);

    Optional<DriverEntity> findByLicenseNumber(String licenseNumber);

    List<DriverEntity> findAllByTenantId(UUID tenantId);

    List<DriverEntity> findAllByTenantIdAndStatus(UUID tenantId, DriverStatus status);

    List<DriverEntity> findAllByTenantIdAndActive(UUID tenantId, boolean active);

    @Query("SELECT d FROM DriverEntity d WHERE d.tenantId = :tenantId AND d.status = 'AVAILABLE'")
    List<DriverEntity> findAvailableByTenantId(@Param("tenantId") UUID tenantId);

    List<DriverEntity> findByCurrentVehicleId(UUID vehicleId);

    @Query("SELECT d FROM DriverEntity d WHERE d.tenantId = :tenantId " +
           "AND d.licenseExpirationDate <= :expirationDate")
    List<DriverEntity> findDriversWithExpiringLicense(@Param("tenantId") UUID tenantId,
                                                        @Param("expirationDate") LocalDate expirationDate);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, DriverStatus status);

    boolean existsByEmail(String email);

    boolean existsByEmailAndTenantId(String email, UUID tenantId);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumberAndTenantId(String documentNumber, UUID tenantId);

    void deleteByIdAndTenantId(UUID id, UUID tenantId);
}

