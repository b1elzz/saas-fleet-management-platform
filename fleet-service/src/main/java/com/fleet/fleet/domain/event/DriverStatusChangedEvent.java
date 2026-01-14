package com.fleet.fleet.domain.event;

import com.fleet.fleet.domain.model.DriverStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event raised when a driver's status changes.
 */
public record DriverStatusChangedEvent(
    UUID eventId,
    Instant occurredOn,
    UUID tenantId,
    UUID driverId,
    String driverName,
    DriverStatus previousStatus,
    DriverStatus newStatus,
    String reason
) {
    public static DriverStatusChangedEvent of(UUID tenantId, UUID driverId, String driverName,
                                               DriverStatus previousStatus, DriverStatus newStatus, 
                                               String reason) {
        return new DriverStatusChangedEvent(
            UUID.randomUUID(),
            Instant.now(),
            tenantId,
            driverId,
            driverName,
            previousStatus,
            newStatus,
            reason
        );
    }

    public String eventType() {
        return "driver.status.changed";
    }
}

