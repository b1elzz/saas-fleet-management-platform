package com.fleet.auth.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain event published when a user logs in.
 */
public record UserLoggedInEvent(
    UUID userId,
    UUID tenantId,
    String email,
    LocalDateTime loginAt
) {
    public static UserLoggedInEvent of(UUID userId, UUID tenantId, String email, LocalDateTime loginAt) {
        return new UserLoggedInEvent(userId, tenantId, email, loginAt);
    }
}

