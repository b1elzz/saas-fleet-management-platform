package com.fleet.auth.infrastructure.adapter;

import com.fleet.auth.domain.event.*;
import com.fleet.auth.domain.service.DomainEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka adapter for publishing domain events.
 * Implements the DomainEventPublisher port.
 */
@Component
public class KafkaDomainEventPublisher implements DomainEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(KafkaDomainEventPublisher.class);
    private static final String AUTH_EVENTS_TOPIC = "auth.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaDomainEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(UserCreatedEvent event) {
        publishEvent("user.created", event);
    }

    @Override
    public void publish(UserLoggedInEvent event) {
        publishEvent("user.logged.in", event);
    }

    @Override
    public void publish(TenantCreatedEvent event) {
        publishEvent("tenant.created", event);
    }

    @Override
    public void publish(PasswordChangedEvent event) {
        publishEvent("password.changed", event);
    }

    private void publishEvent(String eventType, Object event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            String key = eventType + "-" + System.currentTimeMillis();
            
            kafkaTemplate.send(AUTH_EVENTS_TOPIC, key, eventJson)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.debug("Published event {} to topic {}", eventType, AUTH_EVENTS_TOPIC);
                    } else {
                        logger.error("Failed to publish event {} to topic {}", eventType, AUTH_EVENTS_TOPIC, ex);
                    }
                });
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize event {} to JSON", eventType, e);
        }
    }
}

