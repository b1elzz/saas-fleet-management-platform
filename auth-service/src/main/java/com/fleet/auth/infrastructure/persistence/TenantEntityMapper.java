package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Tenant;
import com.fleet.auth.infrastructure.entity.TenantEntity;
import org.springframework.stereotype.Component;

@Component
public class TenantEntityMapper {

    public TenantEntity toEntity(Tenant tenant) {
        if (tenant == null) {
            return null;
        }

        TenantEntity entity = new TenantEntity();
        entity.setId(tenant.getId());
        entity.setName(tenant.getName());
        entity.setCompanyName(tenant.getCompanyName());
        entity.setContactEmail(tenant.getContactEmail().getValue());
        entity.setDocumentNumber(tenant.getDocumentNumber());
        entity.setActive(tenant.isActive());
        entity.setCreatedAt(tenant.getCreatedAt());
        entity.setUpdatedAt(tenant.getUpdatedAt());
        return entity;
    }

    public Tenant toDomain(TenantEntity entity) {
        if (entity == null) {
            return null;
        }

        Tenant tenant = new Tenant(
                entity.getName(),
                entity.getCompanyName(),
                Email.of(entity.getContactEmail()),
                entity.getDocumentNumber()
        );
        tenant.setId(entity.getId());
        tenant.setActive(entity.getActive());
        tenant.setCreatedAt(entity.getCreatedAt());
        tenant.setUpdatedAt(entity.getUpdatedAt());
        return tenant;
    }
}

