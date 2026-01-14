package com.fleet.fleet.domain.event;

import com.fleet.fleet.domain.model.DriverStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event raised when a new driver is created.
 */
public record DriverCreatedEvent(
    UUID eventId,
    Instant occurredOn,
    UUID tenantId,
    UUID driverId,
    String name,
    String email,
    DriverStatus status
) {
    public static DriverCreatedEvent of(UUID tenantId, UUID driverId, String name, 
                                        String email, DriverStatus status) {
        return new DriverCreatedEvent(
            UUID.randomUUID(),
            Instant.now(),
            tenantId,
            driverId,
            name,
            email,
            status
        );
    }

    public String eventType() {
        return "driver.created";
    }
}

