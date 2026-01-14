package com.fleet.auth.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain event published when a user is created.
 */
public record UserCreatedEvent(
    UUID userId,
    UUID tenantId,
    String email,
    String name,
    LocalDateTime createdAt
) {
    public static UserCreatedEvent of(UUID userId, UUID tenantId, String email, String name, LocalDateTime createdAt) {
        return new UserCreatedEvent(userId, tenantId, email, name, createdAt);
    }
}

