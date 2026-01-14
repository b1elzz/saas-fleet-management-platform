package com.fleet.fleet.infrastructure.adapter;

import com.fleet.fleet.application.usecase.*;
import com.fleet.fleet.domain.event.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka adapter for publishing domain events.
 * Implements the event publisher ports from use cases.
 */
@Component
public class KafkaDomainEventPublisher implements
        CreateVehicleUseCase.DomainEventPublisher,
        CreateDriverUseCase.DomainEventPublisher,
        AssignVehicleUseCase.DomainEventPublisher,
        StartRouteUseCase.DomainEventPublisher,
        CompleteRouteUseCase.DomainEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(KafkaDomainEventPublisher.class);
    private static final String FLEET_EVENTS_TOPIC = "fleet.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaDomainEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(VehicleCreatedEvent event) {
        publishEvent("vehicle.created", event);
    }

    @Override
    public void publish(DriverCreatedEvent event) {
        publishEvent("driver.created", event);
    }

    @Override
    public void publish(VehicleAssignedEvent event) {
        publishEvent("vehicle.assigned", event);
    }

    @Override
    public void publish(VehicleStatusChangedEvent event) {
        publishEvent("vehicle.status.changed", event);
    }

    private void publishEvent(String eventType, Object event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            String key = eventType + "-" + System.currentTimeMillis();
            
            kafkaTemplate.send(FLEET_EVENTS_TOPIC, key, eventJson)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.debug("Published event {} to topic {}", eventType, FLEET_EVENTS_TOPIC);
                    } else {
                        logger.error("Failed to publish event {} to topic {}", eventType, FLEET_EVENTS_TOPIC, ex);
                    }
                });
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize event {} to JSON", eventType, e);
        }
    }
}

