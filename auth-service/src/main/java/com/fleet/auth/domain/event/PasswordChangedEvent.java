package com.fleet.auth.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain event published when a user changes their password.
 */
public record PasswordChangedEvent(
    UUID userId,
    UUID tenantId,
    String email,
    LocalDateTime changedAt
) {
    public static PasswordChangedEvent of(UUID userId, UUID tenantId, String email, LocalDateTime changedAt) {
        return new PasswordChangedEvent(userId, tenantId, email, changedAt);
    }
}

