package com.ecommerce.order.domain.port;

import com.ecommerce.order.domain.event.DomainEvent;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Event Publisher Port
 * 
 * Interface for publishing domain events to external systems.
 * Follows Clean Architecture and Dependency Inversion principles.
 * 
 * Design Patterns Applied:
 * - Port/Adapter Pattern: Domain defines interface, infrastructure implements
 * - Publisher Pattern: Publishes events to interested subscribers
 * - Reactive Pattern: Non-blocking operations with Project Reactor
 * 
 * Clean Architecture:
 * - Part of Domain Layer: Defines contract for event publishing
 * - Framework Independent: No external dependencies
 * - Dependency Inversion: Domain defines interface, infrastructure implements
 */
public interface EventPublisher {
    
    /**
     * Publish a single domain event
     * 
     * @param event domain event to publish
     * @return completion signal
     */
    Mono<Void> publish(DomainEvent event);
    
    /**
     * Publish multiple domain events
     * 
     * @param events list of domain events to publish
     * @return completion signal
     */
    Mono<Void> publishAll(List<DomainEvent> events);
    
    /**
     * Publish domain event with retry mechanism
     * 
     * @param event domain event to publish
     * @param maxRetries maximum number of retries
     * @return completion signal
     */
    Mono<Void> publishWithRetry(DomainEvent event, int maxRetries);
    
    /**
     * Publish domain event to specific topic/channel
     * 
     * @param event domain event to publish
     * @param topic target topic or channel
     * @return completion signal
     */
    Mono<Void> publishToTopic(DomainEvent event, String topic);
    
    /**
     * Check if event publisher is healthy and ready
     * 
     * @return true if publisher is ready
     */
    Mono<Boolean> isHealthy();
}