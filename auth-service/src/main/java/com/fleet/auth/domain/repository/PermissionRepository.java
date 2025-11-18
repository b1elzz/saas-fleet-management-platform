package com.fleet.auth.domain.repository;

import com.fleet.auth.domain.model.Permission;

import java.util.List;
import java.util.Optional;

/**
 * Port for Permission repository.
 * Defines the contract for Permission persistence operations.
 */
public interface PermissionRepository {

    Permission save(Permission permission);

    Optional<Permission> findById(Long id);

    Optional<Permission> findByName(String name);

    List<Permission> findAll();

    void deleteById(Long id);
}

