package com.fleet.fleet.infrastructure.controller;

import com.fleet.fleet.application.dto.*;
import com.fleet.fleet.application.usecase.*;
import com.fleet.fleet.domain.model.DriverStatus;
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
 * REST Controller for driver endpoints.
 */
@RestController
@RequestMapping("/api/fleet/drivers")
@Tag(name = "Drivers", description = "Driver management endpoints")
public class DriverController {

    private final CreateDriverUseCase createDriverUseCase;
    private final GetDriverUseCase getDriverUseCase;
    private final ListDriversUseCase listDriversUseCase;
    private final UpdateDriverUseCase updateDriverUseCase;
    private final DeleteDriverUseCase deleteDriverUseCase;

    public DriverController(
            CreateDriverUseCase createDriverUseCase,
            GetDriverUseCase getDriverUseCase,
            ListDriversUseCase listDriversUseCase,
            UpdateDriverUseCase updateDriverUseCase,
            DeleteDriverUseCase deleteDriverUseCase) {
        this.createDriverUseCase = createDriverUseCase;
        this.getDriverUseCase = getDriverUseCase;
        this.listDriversUseCase = listDriversUseCase;
        this.updateDriverUseCase = updateDriverUseCase;
        this.deleteDriverUseCase = deleteDriverUseCase;
    }

    @Operation(summary = "Create a new driver", description = "Creates a new driver in the fleet")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Driver created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "409", description = "Driver with email or document already exists")
    })
    @PostMapping
    public ResponseEntity<DriverResponse> create(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @Valid @RequestBody CreateDriverRequest request) {
        DriverResponse response = createDriverUseCase.execute(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get driver by ID", description = "Retrieves a driver by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Driver found"),
        @ApiResponse(responseCode = "404", description = "Driver not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getById(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id) {
        DriverResponse response = getDriverUseCase.execute(tenantId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "List drivers", description = "Lists all drivers with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Drivers retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<DriverResponse>> list(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestParam(required = false) DriverStatus status,
            @RequestParam(required = false) Boolean active) {
        List<DriverResponse> response = listDriversUseCase.execute(tenantId, status, active);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update driver", description = "Updates an existing driver")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Driver updated successfully"),
        @ApiResponse(responseCode = "404", description = "Driver not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> update(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDriverRequest request) {
        DriverResponse response = updateDriverUseCase.execute(tenantId, id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete driver", description = "Deletes a driver from the fleet")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Driver deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Driver not found"),
        @ApiResponse(responseCode = "400", description = "Driver is on route and cannot be deleted")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID id) {
        deleteDriverUseCase.execute(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}

