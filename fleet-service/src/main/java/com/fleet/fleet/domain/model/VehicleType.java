package com.fleet.fleet.domain.model;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Enum representing types of vehicles in the fleet.
 */
public enum VehicleType {
    
    MOTORCYCLE(
        "Motorcycle",
        Set.of(DriverLicense.Category.A),
        new BigDecimal("0.15"),
        50
    ),
    CAR(
        "Car",
        Set.of(DriverLicense.Category.B),
        new BigDecimal("0.35"),
        500
    ),
    VAN(
        "Van",
        Set.of(DriverLicense.Category.B, DriverLicense.Category.C),
        new BigDecimal("0.50"),
        1500
    ),
    TRUCK_SMALL(
        "Small Truck",
        Set.of(DriverLicense.Category.C),
        new BigDecimal("0.70"),
        3500
    ),
    TRUCK_MEDIUM(
        "Medium Truck",
        Set.of(DriverLicense.Category.C),
        new BigDecimal("0.90"),
        8000
    ),
    TRUCK_LARGE(
        "Large Truck",
        Set.of(DriverLicense.Category.C, DriverLicense.Category.E),
        new BigDecimal("1.20"),
        15000
    ),
    BUS(
        "Bus",
        Set.of(DriverLicense.Category.D),
        new BigDecimal("1.00"),
        0
    ),
    MINIBUS(
        "Minibus",
        Set.of(DriverLicense.Category.D),
        new BigDecimal("0.65"),
        0
    );

    private final String displayName;
    private final Set<DriverLicense.Category> requiredCategories;
    private final BigDecimal costPerKm;
    private final int maxCargoWeightKg;

    VehicleType(String displayName, Set<DriverLicense.Category> requiredCategories, 
                BigDecimal costPerKm, int maxCargoWeightKg) {
        this.displayName = displayName;
        this.requiredCategories = requiredCategories;
        this.costPerKm = costPerKm;
        this.maxCargoWeightKg = maxCargoWeightKg;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Set<DriverLicense.Category> getRequiredCategories() {
        return requiredCategories;
    }

    public BigDecimal getCostPerKm() {
        return costPerKm;
    }

    public int getMaxCargoWeightKg() {
        return maxCargoWeightKg;
    }

    public boolean isCargoVehicle() {
        return maxCargoWeightKg > 0;
    }

    public boolean isPassengerVehicle() {
        return this == BUS || this == MINIBUS || this == CAR;
    }
}

