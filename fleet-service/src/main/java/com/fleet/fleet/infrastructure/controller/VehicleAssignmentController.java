package com.fleet.fleet.infrastructure.controller;

import com.fleet.fleet.application.dto.*;
import com.fleet.fleet.application.usecase.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for vehicle assignment and route operations.
 */
@RestController
@RequestMapping("/api/fleet")
@Tag(name = "Vehicle Assignment", description = "Vehicle assignment and route management endpoints")
public class VehicleAssignmentController {

    private final AssignVehicleUseCase assignVehicleUseCase;
    private final StartRouteUseCase startRouteUseCase;
    private final CompleteRouteUseCase completeRouteUseCase;

    public VehicleAssignmentController(
            AssignVehicleUseCase assignVehicleUseCase,
            StartRouteUseCase startRouteUseCase,
            CompleteRouteUseCase completeRouteUseCase) {
        this.assignVehicleUseCase = assignVehicleUseCase;
        this.startRouteUseCase = startRouteUseCase;
        this.completeRouteUseCase = completeRouteUseCase;
    }

    @Operation(summary = "Assign vehicle to driver", description = "Assigns a vehicle to a driver")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Vehicle assigned successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid operation"),
        @ApiResponse(responseCode = "404", description = "Vehicle or driver not found")
    })
    @PostMapping("/assignments")
    public ResponseEntity<Void> assignVehicle(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @Valid @RequestBody AssignVehicleRequest request) {
        assignVehicleUseCase.execute(tenantId, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Start route", description = "Starts a route for a vehicle and driver")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Route started successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid operation"),
        @ApiResponse(responseCode = "404", description = "Vehicle or driver not found")
    })
    @PostMapping("/routes/start")
    public ResponseEntity<Void> startRoute(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @Valid @RequestBody StartRouteRequest request) {
        startRouteUseCase.execute(tenantId, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Complete route", description = "Completes a route and updates vehicle/driver status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Route completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid operation"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    @PostMapping("/vehicles/{vehicleId}/routes/complete")
    public ResponseEntity<Void> completeRoute(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID vehicleId,
            @Valid @RequestBody CompleteRouteRequest request) {
        completeRouteUseCase.execute(tenantId, vehicleId, request);
        return ResponseEntity.noContent().build();
    }
}

