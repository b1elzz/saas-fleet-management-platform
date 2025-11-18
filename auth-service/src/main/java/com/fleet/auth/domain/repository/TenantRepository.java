package com.fleet.auth.domain.repository;

import com.fleet.auth.domain.model.Tenant;

import java.util.Optional;
import java.util.UUID;

/**
 * Port for Tenant repository.
 * Defines the contract for Tenant persistence operations.
 */
public interface TenantRepository {

    Tenant save(Tenant tenant);

    Optional<Tenant> findById(UUID id);

    Optional<Tenant> findByDocumentNumber(String documentNumber);

    Optional<Tenant> findByContactEmail(String email);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByContactEmail(String email);

    void deleteById(UUID id);
}

