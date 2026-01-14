package com.fleet.fleet.domain.event;

import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event raised when a new vehicle is created.
 */
public record VehicleCreatedEvent(
    UUID eventId,
    Instant occurredOn,
    UUID tenantId,
    UUID vehicleId,
    String licensePlate,
    String brand,
    String model,
    VehicleType type,
    VehicleStatus status
) {
    public static VehicleCreatedEvent of(UUID tenantId, UUID vehicleId, String licensePlate,
                                         String brand, String model, VehicleType type, VehicleStatus status) {
        return new VehicleCreatedEvent(
            UUID.randomUUID(),
            Instant.now(),
            tenantId,
            vehicleId,
            licensePlate,
            brand,
            model,
            type,
            status
        );
    }

    public String eventType() {
        return "vehicle.created";
    }
}

