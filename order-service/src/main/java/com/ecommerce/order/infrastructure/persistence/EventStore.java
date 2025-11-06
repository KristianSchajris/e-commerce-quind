package com.ecommerce.order.infrastructure.persistence;

import com.ecommerce.order.domain.event.DomainEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Event Store interface for persisting and retrieving domain events
 * 
 * This interface defines the contract for event storage in the context
 * of Event Sourcing. It provides methods to save events, retrieve event
 * history, and manage snapshots for performance optimization.
 */
public interface EventStore {
    
    /**
     * Save a domain event to the event store
     * 
     * @param event the domain event to save
     * @return Mono that completes when the event is saved
     */
    Mono<Void> saveEvent(DomainEvent event);
    
    /**
     * Save multiple domain events atomically
     * 
     * @param events the domain events to save
     * @return Mono that completes when all events are saved
     */
    Mono<Void> saveEvents(Flux<DomainEvent> events);
    
    /**
     * Get all events for a specific aggregate
     * 
     * @param aggregateId the aggregate identifier
     * @return Flux of domain events ordered by version
     */
    Flux<DomainEvent> getEvents(String aggregateId);
    
    /**
     * Get events for a specific aggregate after a given version
     * 
     * @param aggregateId the aggregate identifier
     * @param afterVersion the version after which to retrieve events
     * @return Flux of domain events ordered by version
     */
    Flux<DomainEvent> getEventsAfterVersion(String aggregateId, Long afterVersion);
    
    /**
     * Get events for a specific aggregate within a version range
     * 
     * @param aggregateId the aggregate identifier
     * @param fromVersion the starting version (inclusive)
     * @param toVersion the ending version (inclusive)
     * @return Flux of domain events ordered by version
     */
    Flux<DomainEvent> getEventsBetweenVersions(String aggregateId, Long fromVersion, Long toVersion);
    
    /**
     * Get the latest version number for an aggregate
     * 
     * @param aggregateId the aggregate identifier
     * @return Mono containing the latest version, or 0 if no events exist
     */
    Mono<Long> getLatestVersion(String aggregateId);
    
    /**
     * Check if events exist for a specific aggregate
     * 
     * @param aggregateId the aggregate identifier
     * @return Mono containing true if events exist, false otherwise
     */
    Mono<Boolean> hasEvents(String aggregateId);
    
    /**
     * Save a snapshot of an aggregate for performance optimization
     * 
     * @param aggregateId the aggregate identifier
     * @param snapshot the serialized snapshot data
     * @param version the version at which the snapshot was taken
     * @return Mono that completes when the snapshot is saved
     */
    Mono<Void> saveSnapshot(String aggregateId, String snapshot, Long version);
    
    /**
     * Get the latest snapshot for an aggregate
     * 
     * @param aggregateId the aggregate identifier
     * @return Mono containing the snapshot data and version, or empty if no snapshot exists
     */
    Mono<AggregateSnapshot> getLatestSnapshot(String aggregateId);
    
    /**
     * Delete all events and snapshots for an aggregate (use with caution)
     * 
     * @param aggregateId the aggregate identifier
     * @return Mono that completes when all data is deleted
     */
    Mono<Void> deleteAggregate(String aggregateId);
    
    /**
     * Get events by correlation ID for cross-aggregate tracing
     * 
     * @param correlationId the correlation identifier
     * @return Flux of domain events with the given correlation ID
     */
    Flux<DomainEvent> getEventsByCorrelationId(String correlationId);
    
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