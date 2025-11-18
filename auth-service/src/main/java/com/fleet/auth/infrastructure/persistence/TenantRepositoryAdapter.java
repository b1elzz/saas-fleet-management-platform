package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Tenant;
import com.fleet.auth.domain.repository.TenantRepository;
import com.fleet.auth.infrastructure.entity.TenantEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TenantRepositoryAdapter implements TenantRepository {

    private final TenantJpaRepository jpaRepository;
    private final TenantEntityMapper mapper;

    public TenantRepositoryAdapter(TenantJpaRepository jpaRepository, TenantEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Tenant save(Tenant tenant) {
        TenantEntity entity = mapper.toEntity(tenant);
        entity = jpaRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Tenant> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Tenant> findByDocumentNumber(String documentNumber) {
        return jpaRepository.findByDocumentNumber(documentNumber)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Tenant> findByContactEmail(String email) {
        return jpaRepository.findByContactEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByDocumentNumber(String documentNumber) {
        return jpaRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    public boolean existsByContactEmail(String email) {
        return jpaRepository.existsByContactEmail(email);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}

