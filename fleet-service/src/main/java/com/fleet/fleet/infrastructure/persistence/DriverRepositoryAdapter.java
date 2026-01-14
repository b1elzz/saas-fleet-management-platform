package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.DriverStatus;
import com.fleet.fleet.domain.repository.DriverRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class DriverRepositoryAdapter implements DriverRepository {

    private final DriverJpaRepository jpaRepository;
    private final DriverEntityMapper mapper;

    public DriverRepositoryAdapter(DriverJpaRepository jpaRepository, DriverEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Driver save(Driver driver) {
        DriverEntity entity = mapper.toEntity(driver);
        entity = jpaRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Driver> findById(UUID id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByIdAndTenantId(UUID id, UUID tenantId) {
        return jpaRepository.findByIdAndTenantId(id, tenantId)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByEmailAndTenantId(String email, UUID tenantId) {
        return jpaRepository.findByEmailAndTenantId(email, tenantId)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByDocumentNumber(String documentNumber) {
        return jpaRepository.findByDocumentNumber(documentNumber)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByDocumentNumberAndTenantId(String documentNumber, UUID tenantId) {
        return jpaRepository.findByDocumentNumberAndTenantId(documentNumber, tenantId)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByLicenseNumber(String licenseNumber) {
        return jpaRepository.findByLicenseNumber(licenseNumber)
            .map(mapper::toDomain);
    }

    @Override
    public List<Driver> findAllByTenantId(UUID tenantId) {
        return jpaRepository.findAllByTenantId(tenantId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findAllByTenantIdAndStatus(UUID tenantId, DriverStatus status) {
        return jpaRepository.findAllByTenantIdAndStatus(tenantId, status).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findAllByTenantIdAndActive(UUID tenantId, boolean active) {
        return jpaRepository.findAllByTenantIdAndActive(tenantId, active).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findAvailableByTenantId(UUID tenantId) {
        return jpaRepository.findAvailableByTenantId(tenantId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findByCurrentVehicleId(UUID vehicleId) {
        return jpaRepository.findByCurrentVehicleId(vehicleId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findDriversWithExpiringLicense(UUID tenantId, int daysUntilExpiration) {
        LocalDate expirationDate = LocalDate.now().plusDays(daysUntilExpiration);
        return jpaRepository.findDriversWithExpiringLicense(tenantId, expirationDate).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return jpaRepository.countByTenantId(tenantId);
    }

    @Override
    public long countByTenantIdAndStatus(UUID tenantId, DriverStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByEmailAndTenantId(String email, UUID tenantId) {
        return jpaRepository.existsByEmailAndTenantId(email, tenantId);
    }

    @Override
    public boolean existsByDocumentNumber(String documentNumber) {
        return jpaRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    public boolean existsByDocumentNumberAndTenantId(String documentNumber, UUID tenantId) {
        return jpaRepository.existsByDocumentNumberAndTenantId(documentNumber, tenantId);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByIdAndTenantId(UUID id, UUID tenantId) {
        jpaRepository.deleteByIdAndTenantId(id, tenantId);
    }
}

