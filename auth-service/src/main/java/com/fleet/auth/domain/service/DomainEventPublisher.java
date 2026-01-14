package com.fleet.auth.domain.service;

import com.fleet.auth.domain.event.*;

/**
 * Port for publishing domain events.
 * Implementations should handle event publishing (e.g., to Kafka, message queue, etc.).
 */
public interface DomainEventPublisher {
    
    void publish(UserCreatedEvent event);
    
    void publish(UserLoggedInEvent event);
    
    void publish(TenantCreatedEvent event);
    
    void publish(PasswordChangedEvent event);
}

