package com.fleet.auth.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a Tenant ID.
 * Wraps UUID to provide type safety and validation.
 */
public final class TenantId {

    private final UUID value;

    private TenantId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        this.value = value;
    }

    public static TenantId of(UUID value) {
        return new TenantId(value);
    }

    public static TenantId of(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Tenant ID string cannot be null or blank");
        }
        try {
            return new TenantId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Tenant ID format: " + value, e);
        }
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TenantId tenantId = (TenantId) o;
        return Objects.equals(value, tenantId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

