package com.fleet.fleet.infrastructure.persistence;

import com.fleet.fleet.domain.model.LicensePlate;
import com.fleet.fleet.domain.model.Vehicle;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;
import com.fleet.fleet.domain.repository.VehicleRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class VehicleRepositoryAdapter implements VehicleRepository {

    private final VehicleJpaRepository jpaRepository;
    private final VehicleEntityMapper mapper;

    public VehicleRepositoryAdapter(VehicleJpaRepository jpaRepository, VehicleEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        VehicleEntity entity = mapper.toEntity(vehicle);
        entity = jpaRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Vehicle> findById(UUID id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findByIdAndTenantId(UUID id, UUID tenantId) {
        return jpaRepository.findByIdAndTenantId(id, tenantId)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findByLicensePlate(LicensePlate licensePlate) {
        return jpaRepository.findByLicensePlate(licensePlate.getValue())
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findByLicensePlateAndTenantId(LicensePlate licensePlate, UUID tenantId) {
        return jpaRepository.findByLicensePlateAndTenantId(licensePlate.getValue(), tenantId)
            .map(mapper::toDomain);
    }

    @Override
    public List<Vehicle> findAllByTenantId(UUID tenantId) {
        return jpaRepository.findAllByTenantId(tenantId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findAllByTenantIdAndStatus(UUID tenantId, VehicleStatus status) {
        return jpaRepository.findAllByTenantIdAndStatus(tenantId, status).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findAllByTenantIdAndType(UUID tenantId, VehicleType type) {
        return jpaRepository.findAllByTenantIdAndType(tenantId, type).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findAllByTenantIdAndActive(UUID tenantId, boolean active) {
        return jpaRepository.findAllByTenantIdAndActive(tenantId, active).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findAvailableByTenantId(UUID tenantId) {
        return jpaRepository.findAvailableByTenantId(tenantId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findByCurrentDriverId(UUID driverId) {
        return jpaRepository.findByCurrentDriverId(driverId).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findVehiclesNeedingMaintenance(UUID tenantId) {
        return jpaRepository.findVehiclesNeedingMaintenance(tenantId, LocalDate.now()).stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return jpaRepository.countByTenantId(tenantId);
    }

    @Override
    public long countByTenantIdAndStatus(UUID tenantId, VehicleStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    public boolean existsByLicensePlate(LicensePlate licensePlate) {
        return jpaRepository.existsByLicensePlate(licensePlate.getValue());
    }

    @Override
    public boolean existsByLicensePlateAndTenantId(LicensePlate licensePlate, UUID tenantId) {
        return jpaRepository.existsByLicensePlateAndTenantId(licensePlate.getValue(), tenantId);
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

