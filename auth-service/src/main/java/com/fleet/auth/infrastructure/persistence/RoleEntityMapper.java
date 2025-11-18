package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.domain.model.Permission;
import com.fleet.auth.domain.model.Role;
import com.fleet.auth.infrastructure.entity.PermissionEntity;
import com.fleet.auth.infrastructure.entity.RoleEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RoleEntityMapper {

    private final PermissionEntityMapper permissionMapper;

    public RoleEntityMapper(PermissionEntityMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    public RoleEntity toEntity(Role role) {
        if (role == null) {
            return null;
        }

        RoleEntity entity = new RoleEntity();
        entity.setId(role.getId());
        entity.setName(role.getName());
        entity.setDescription(role.getDescription());
        
        entity.setPermissions(role.getPermissions().stream()
                .map(permissionMapper::toEntity)
                .collect(Collectors.toSet()));
        
        return entity;
    }

    public Role toDomain(RoleEntity entity) {
        if (entity == null) {
            return null;
        }

        Role role = new Role(entity.getName(), entity.getDescription());
        role.setId(entity.getId());
        
        entity.getPermissions().forEach(permissionEntity -> {
            role.addPermission(permissionMapper.toDomain(permissionEntity));
        });
        
        return role;
    }
}

