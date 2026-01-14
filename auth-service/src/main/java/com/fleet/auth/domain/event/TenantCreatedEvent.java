package com.fleet.auth.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain event published when a tenant is created.
 */
public record TenantCreatedEvent(
    UUID tenantId,
    String name,
    String companyName,
    String contactEmail,
    String documentNumber,
    LocalDateTime createdAt
) {
    public static TenantCreatedEvent of(UUID tenantId, String name, String companyName, 
                                         String contactEmail, String documentNumber, LocalDateTime createdAt) {
        return new TenantCreatedEvent(tenantId, name, companyName, contactEmail, documentNumber, createdAt);
    }
}

