package com.fleet.fleet.infrastructure.controller;

import com.fleet.fleet.application.dto.*;
import com.fleet.fleet.application.usecase.*;
import com.fleet.fleet.domain.model.VehicleStatus;
import com.fleet.fleet.domain.model.VehicleType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for vehicle endpoints.
 */
@RestController
@RequestMapping("/api/fleet/vehicles")
@Tag(name = "Vehicles", description = "Vehicle management endpoints")
public class VehicleController {

    private final CreateVehicleUseCase createVehicleUseCase;
    private final GetVehicleUseCase getVehicleUseCase;
    private final ListVehiclesUseCase listVehiclesUseCase;
    private final UpdateVehicleUseCase updateVehicleUseCase;
    private final DeleteVehicleUseCase deleteVehicleUseCase;
    private final GetVehicleAvailabilityUseCase getVehicleAvailabilityUseCase;

    public VehicleController(
            CreateVehicleUseCase createVehicleUseCase,
            GetVehicleUseCase getVehicleUseCase,
            ListVehiclesUseCase listVehiclesUseCase,
            UpdateVehicleUseCase updateVehicleUseCase,
            DeleteVehicleUseCase deleteVehicleUseCase,
            GetVehicleAvailabilityUseCase getVehicleAvailabilityUseCase) {
        this.createVehicleUseCase = createVehicleUseCase;
        this.getVehicleUseCase = getVehicleUseCase;
        this.listVehiclesUseCase = listVehiclesUseCase;
        this.updateVehicleUseCase = updateVehicleUseCase;
        this.deleteVehicleUseCase = deleteVehicleUseCase;
        this.getVehicleAvailabilityUseCase = getVehicleAvailabilityUseCase;
    }

    @Operation(summary = "Create a new vehicle", description = "Creates a new vehicle in the fleet")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Vehicle created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "409", description = "Vehicle with license plate already exists")
    })
    @PostMapping
    public ResponseEntity<VehicleResponse> create(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @Valid @RequestBody CreateVehicleRequest request) {
        VehicleResponse response = createVehicleUseCase.execute(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get vehicle by ID", description = "Retrieves a vehicle by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicle found"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getById(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id) {
        VehicleResponse response = getVehicleUseCase.execute(tenantId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "List vehicles", description = "Lists all vehicles with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<VehicleResponse>> list(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType type,
            @RequestParam(required = false) Boolean active) {
        List<VehicleResponse> response = listVehiclesUseCase.execute(tenantId, status, type, active);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update vehicle", description = "Updates an existing vehicle")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicle updated successfully"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> update(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateVehicleRequest request) {
        VehicleResponse response = updateVehicleUseCase.execute(tenantId, id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete vehicle", description = "Deletes a vehicle from the fleet")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Vehicle deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found"),
        @ApiResponse(responseCode = "400", description = "Vehicle is in use and cannot be deleted")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id) {
        deleteVehicleUseCase.execute(tenantId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get vehicle availability", description = "Gets availability statistics for vehicles")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability information retrieved")
    })
    @GetMapping("/availability")
    public ResponseEntity<VehicleAvailabilityResponse> getAvailability(
            @RequestHeader("X-Tenant-Id") UUID tenantId) {
        VehicleAvailabilityResponse response = getVehicleAvailabilityUseCase.execute(tenantId);
        return ResponseEntity.ok(response);
    }
}

