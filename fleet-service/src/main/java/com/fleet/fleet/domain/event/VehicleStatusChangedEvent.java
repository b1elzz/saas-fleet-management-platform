package com.fleet.fleet.domain.event;

import com.fleet.fleet.domain.model.VehicleStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event raised when a vehicle's status changes.
 */
public record VehicleStatusChangedEvent(
    UUID eventId,
    Instant occurredOn,
    UUID tenantId,
    UUID vehicleId,
    String licensePlate,
    VehicleStatus previousStatus,
    VehicleStatus newStatus,
    String reason
) {
    public static VehicleStatusChangedEvent of(UUID tenantId, UUID vehicleId, String licensePlate,
                                                VehicleStatus previousStatus, VehicleStatus newStatus, 
                                                String reason) {
        return new VehicleStatusChangedEvent(
            UUID.randomUUID(),
            Instant.now(),
            tenantId,
            vehicleId,
            licensePlate,
            previousStatus,
            newStatus,
            reason
        );
    }

    public String eventType() {
        return "vehicle.status.changed";
    }
}

