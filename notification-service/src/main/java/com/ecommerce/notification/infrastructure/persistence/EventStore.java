package com.ecommerce.notification.infrastructure.persistence;

import com.ecommerce.notification.domain.event.DomainEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Event Store interface for persisting and retrieving payment domain events
 */
public interface EventStore {
    
    /**
     * Save a domain event to the event store
     */
    Mono<Void> saveEvent(DomainEvent event);
    
    /**
     * Save multiple domain events atomically
     */
    Mono<Void> saveEvents(Flux<DomainEvent> events);
    
    /**
     * Get all events for a specific payment aggregate
     */
    Flux<DomainEvent> getEvents(String aggregateId);
    
    /**
     * Get events for a specific aggregate after a given version
     */
    Flux<DomainEvent> getEventsAfterVersion(String aggregateId, Long afterVersion);
    
    /**
     * Get events for a specific aggregate within a version range
     */
    Flux<DomainEvent> getEventsBetweenVersions(String aggregateId, Long fromVersion, Long toVersion);
    
    /**
     * Get the latest version number for an aggregate
     */
    Mono<Long> getLatestVersion(String aggregateId);
    
    /**
     * Check if events exist for a specific aggregate
     */
    Mono<Boolean> hasEvents(String aggregateId);
    
    /**
     * Save a snapshot of an aggregate for performance optimization
     */
    Mono<Void> saveSnapshot(String aggregateId, String snapshot, Long version);
    
    /**
     * Get the latest snapshot for an aggregate
     */
    Mono<AggregateSnapshot> getLatestSnapshot(String aggregateId);
    
    /**
     * Delete all events and snapshots for an aggregate (use with caution)
     */
    Mono<Void> deleteAggregate(String aggregateId);
    
    /**
     * Get events by correlation ID for cross-aggregate tracing
     */
    Flux<DomainEvent> getEventsByCorrelationId(String correlationId);
    
    /**
     * Get events by order ID for notification-order correlation
     */
    Flux<DomainEvent> getEventsByOrderId(String orderId);
    
    /**
     * Get events by payment ID for notification-payment correlation
     */
    Flux<DomainEvent> getEventsByPaymentId(String paymentId);
    
    /**
     * Get events by notification type for analytics
     */
    Flux<DomainEvent> getEventsByNotificationType(String notificationType);
    
    /**
     * Get events by channel for delivery analytics
     */
    Flux<DomainEvent> getEventsByChannel(String channel);
    
    /**
     * Represents a snapshot of an aggregate at a specific version
     */
    class AggregateSnapshot {
        private final String aggregateId;
        private final String snapshotData;
        private final Long version;
        private final java.time.Instant createdAt;
        
        public AggregateSnapshot(String aggregateId, String snapshotData, Long version, java.time.Instant createdAt) {
            this.aggregateId = aggregateId;
            this.snapshotData = snapshotData;
            this.version = version;
            this.createdAt = createdAt;
        }
        
        public String getAggregateId() { return aggregateId; }
        public String getSnapshotData() { return snapshotData; }
        public Long getVersion() { return version; }
        public java.time.Instant getCreatedAt() { return createdAt; }
    }
}