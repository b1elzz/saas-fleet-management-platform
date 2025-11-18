package com.fleet.auth.domain.repository;

import com.fleet.auth.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Port for User repository.
 * Defines the contract for User persistence operations.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndTenantId(String email, UUID tenantId);

    boolean existsByEmail(String email);

    boolean existsByEmailAndTenantId(String email, UUID tenantId);

    void deleteById(UUID id);
}

