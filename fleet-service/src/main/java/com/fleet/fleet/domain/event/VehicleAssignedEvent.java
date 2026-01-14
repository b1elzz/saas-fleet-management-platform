package com.fleet.fleet.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event raised when a driver is assigned to a vehicle.
 */
public record VehicleAssignedEvent(
    UUID eventId,
    Instant occurredOn,
    UUID tenantId,
    UUID vehicleId,
    String licensePlate,
    UUID driverId,
    String driverName
) {
    public static VehicleAssignedEvent of(UUID tenantId, UUID vehicleId, String licensePlate,
                                          UUID driverId, String driverName) {
        return new VehicleAssignedEvent(
            UUID.randomUUID(),
            Instant.now(),
            tenantId,
            vehicleId,
            licensePlate,
            driverId,
            driverName
        );
    }

    public String eventType() {
        return "vehicle.assigned";
    }
}

