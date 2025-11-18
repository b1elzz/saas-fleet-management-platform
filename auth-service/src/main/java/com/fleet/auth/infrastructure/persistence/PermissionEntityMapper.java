package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.domain.model.Permission;
import com.fleet.auth.infrastructure.entity.PermissionEntity;
import org.springframework.stereotype.Component;

@Component
public class PermissionEntityMapper {

    public PermissionEntity toEntity(Permission permission) {
        if (permission == null) {
            return null;
        }

        PermissionEntity entity = new PermissionEntity();
        entity.setId(permission.getId());
        entity.setName(permission.getName());
        entity.setDescription(permission.getDescription());
        entity.setResource(permission.getResource());
        entity.setAction(permission.getAction());
        return entity;
    }

    public Permission toDomain(PermissionEntity entity) {
        if (entity == null) {
            return null;
        }

        Permission permission = new Permission(
                entity.getName(),
                entity.getResource(),
                entity.getAction()
        );
        permission.setId(entity.getId());
        permission.setDescription(entity.getDescription());
        return permission;
    }
}

