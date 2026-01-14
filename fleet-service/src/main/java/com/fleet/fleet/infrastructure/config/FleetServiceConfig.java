package com.fleet.fleet.infrastructure.config;

import com.fleet.fleet.application.usecase.*;
import com.fleet.fleet.domain.repository.DriverRepository;
import com.fleet.fleet.domain.repository.VehicleRepository;
import com.fleet.fleet.domain.service.VehicleAssignmentService;
import com.fleet.fleet.infrastructure.adapter.KafkaDomainEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Fleet Service beans.
 */
@Configuration
public class FleetServiceConfig {

    @Bean
    public VehicleAssignmentService vehicleAssignmentService() {
        return new VehicleAssignmentService();
    }

    @Bean
    public CreateVehicleUseCase createVehicleUseCase(
            VehicleRepository vehicleRepository,
            KafkaDomainEventPublisher eventPublisher) {
        return new CreateVehicleUseCase(vehicleRepository, eventPublisher);
    }

    @Bean
    public GetVehicleUseCase getVehicleUseCase(VehicleRepository vehicleRepository) {
        return new GetVehicleUseCase(vehicleRepository);
    }

    @Bean
    public ListVehiclesUseCase listVehiclesUseCase(VehicleRepository vehicleRepository) {
        return new ListVehiclesUseCase(vehicleRepository);
    }

    @Bean
    public UpdateVehicleUseCase updateVehicleUseCase(VehicleRepository vehicleRepository) {
        return new UpdateVehicleUseCase(vehicleRepository);
    }

    @Bean
    public DeleteVehicleUseCase deleteVehicleUseCase(VehicleRepository vehicleRepository) {
        return new DeleteVehicleUseCase(vehicleRepository);
    }

    @Bean
    public CreateDriverUseCase createDriverUseCase(
            DriverRepository driverRepository,
            KafkaDomainEventPublisher eventPublisher) {
        return new CreateDriverUseCase(driverRepository, eventPublisher);
    }

    @Bean
    public GetDriverUseCase getDriverUseCase(DriverRepository driverRepository) {
        return new GetDriverUseCase(driverRepository);
    }

    @Bean
    public ListDriversUseCase listDriversUseCase(DriverRepository driverRepository) {
        return new ListDriversUseCase(driverRepository);
    }

    @Bean
    public UpdateDriverUseCase updateDriverUseCase(DriverRepository driverRepository) {
        return new UpdateDriverUseCase(driverRepository);
    }

    @Bean
    public DeleteDriverUseCase deleteDriverUseCase(DriverRepository driverRepository) {
        return new DeleteDriverUseCase(driverRepository);
    }

    @Bean
    public AssignVehicleUseCase assignVehicleUseCase(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleAssignmentService assignmentService,
            KafkaDomainEventPublisher eventPublisher) {
        return new AssignVehicleUseCase(
            vehicleRepository,
            driverRepository,
            assignmentService,
            eventPublisher
        );
    }

    @Bean
    public StartRouteUseCase startRouteUseCase(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleAssignmentService assignmentService,
            KafkaDomainEventPublisher eventPublisher) {
        return new StartRouteUseCase(
            vehicleRepository,
            driverRepository,
            assignmentService,
            eventPublisher
        );
    }

    @Bean
    public CompleteRouteUseCase completeRouteUseCase(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleAssignmentService assignmentService,
            KafkaDomainEventPublisher eventPublisher) {
        return new CompleteRouteUseCase(
            vehicleRepository,
            driverRepository,
            assignmentService,
            eventPublisher
        );
    }

    @Bean
    public GetVehicleAvailabilityUseCase getVehicleAvailabilityUseCase(
            VehicleRepository vehicleRepository) {
        return new GetVehicleAvailabilityUseCase(vehicleRepository);
    }
}

