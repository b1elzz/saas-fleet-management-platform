package com.fleet.auth.infrastructure.persistence;

import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Password;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.infrastructure.entity.RoleEntity;
import com.fleet.auth.infrastructure.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserEntityMapper {

    private final RoleEntityMapper roleMapper;

    public UserEntityMapper(RoleEntityMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    public UserEntity toEntity(User user) {
        if (user == null) {
            return null;
        }

        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setTenantId(user.getTenantId());
        entity.setName(user.getName());
        entity.setEmail(user.getEmail().getValue());
        entity.setPasswordHash(user.getPassword().getHashedValue());
        // BCrypt doesn't need separate salt, but keep field for backward compatibility
        entity.setPasswordSalt(user.getPassword().getSalt());
        entity.setActive(user.isActive());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setUpdatedAt(user.getUpdatedAt());
        entity.setLastLoginAt(user.getLastLoginAt());
        
        // Map roles
        entity.setRoles(user.getRoles().stream()
                .map(roleMapper::toEntity)
                .collect(Collectors.toSet()));
        
        return entity;
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        // Support both BCrypt (new) and SHA-256 (legacy) hashes
        Password password;
        if (entity.getPasswordHash() != null && 
            (entity.getPasswordHash().startsWith("$2a$") || entity.getPasswordHash().startsWith("$2b$"))) {
            // BCrypt hash (new format)
            password = Password.fromHashed(entity.getPasswordHash());
        } else {
            // Legacy SHA-256 hash - use deprecated method for backward compatibility
            password = Password.fromHashed(entity.getPasswordHash(), entity.getPasswordSalt() != null ? entity.getPasswordSalt() : "");
        }
        
        User user = new User(
                entity.getTenantId(),
                entity.getName(),
                Email.of(entity.getEmail()),
                password
        );
        user.setId(entity.getId());
        user.setActive(entity.getActive());
        user.setCreatedAt(entity.getCreatedAt());
        user.setUpdatedAt(entity.getUpdatedAt());
        user.setLastLoginAt(entity.getLastLoginAt());
        
        // Map roles
        entity.getRoles().forEach(roleEntity -> {
            user.assignRole(roleMapper.toDomain(roleEntity));
        });
        
        return user;
    }
}

