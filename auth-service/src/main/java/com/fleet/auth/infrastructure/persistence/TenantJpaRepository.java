package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.infrastructure.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantJpaRepository extends JpaRepository<TenantEntity, UUID> {

    Optional<TenantEntity> findByDocumentNumber(String documentNumber);

    Optional<TenantEntity> findByContactEmail(String email);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByContactEmail(String email);
}

