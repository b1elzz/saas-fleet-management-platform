package com.fleet.auth.domain.repository;

import com.fleet.auth.domain.model.Role;

import java.util.List;
import java.util.Optional;

/**
 * Port for Role repository.
 * Defines the contract for Role persistence operations.
 */
public interface RoleRepository {

    Role save(Role role);

    Optional<Role> findById(Long id);

    Optional<Role> findByName(String name);

    List<Role> findAll();

    void deleteById(Long id);
}

