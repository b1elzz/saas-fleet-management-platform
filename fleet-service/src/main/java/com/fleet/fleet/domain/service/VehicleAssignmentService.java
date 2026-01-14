package com.fleet.fleet.domain.service;

import com.fleet.fleet.domain.model.Driver;
import com.fleet.fleet.domain.model.Vehicle;

/**
 * Domain Service for vehicle-driver assignment operations.
 * Encapsulates business logic that spans multiple aggregates.
 */
public class VehicleAssignmentService {

    /**
     * Assigns a driver to a vehicle, validating all business rules.
     *
     * @param vehicle The vehicle to be assigned
     * @param driver  The driver to assign to the vehicle
     * @throws IllegalStateException if assignment is not possible
     */
    public void assignDriverToVehicle(Vehicle vehicle, Driver driver) {
        validateAssignment(vehicle, driver);
        
        vehicle.assignDriver(driver.getId());
        driver.assignVehicle(vehicle);
    }

    /**
     * Starts a route for the given vehicle and driver.
     *
     * @param vehicle The vehicle for the route
     * @param driver  The driver for the route
     * @throws IllegalStateException if route cannot be started
     */
    public void startRoute(Vehicle vehicle, Driver driver) {
        if (!vehicle.getCurrentDriverId().equals(driver.getId())) {
            throw new IllegalStateException("Driver is not assigned to this vehicle");
        }
        
        vehicle.startRoute();
        driver.startRoute();
    }

    /**
     * Completes a route for the given vehicle and driver.
     *
     * @param vehicle          The vehicle that completed the route
     * @param driver           The driver that completed the route
     * @param distanceTraveled The distance traveled in kilometers
     * @param driverRating     Optional rating for the driver (1-5)
     */
    public void completeRoute(Vehicle vehicle, Driver driver, 
                              java.math.BigDecimal distanceTraveled, Double driverRating) {
        vehicle.completeRoute(distanceTraveled);
        driver.completeRoute(driverRating);
    }

    /**
     * Releases a driver from a vehicle.
     *
     * @param vehicle The vehicle to release from
     * @param driver  The driver to release
     */
    public void releaseDriver(Vehicle vehicle, Driver driver) {
        vehicle.releaseDriver();
        driver.releaseVehicle();
    }

    private void validateAssignment(Vehicle vehicle, Driver driver) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null");
        }
        if (!vehicle.getTenantId().equals(driver.getTenantId())) {
            throw new IllegalStateException("Vehicle and driver must belong to the same tenant");
        }
        if (!vehicle.isActive()) {
            throw new IllegalStateException("Vehicle is not active");
        }
        if (!driver.isActive()) {
            throw new IllegalStateException("Driver is not active");
        }
        if (!vehicle.getStatus().canBeAssigned()) {
            throw new IllegalStateException("Vehicle is not available for assignment");
        }
        if (!driver.getStatus().canBeAssigned()) {
            throw new IllegalStateException("Driver is not available for assignment");
        }
        if (driver.getLicense().isExpired()) {
            throw new IllegalStateException("Driver's license has expired");
        }
        if (!driver.canDrive(vehicle.getType())) {
            throw new IllegalStateException("Driver does not have required license category");
        }
    }
}

