package com.ecommerce.payment.domain.aggregate;

import com.ecommerce.payment.domain.event.DomainEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all aggregate roots in the payment domain
 * 
 * Provides event sourcing capabilities by tracking uncommitted events
 * that represent state changes in the aggregate. These events can be
 * persisted to an event store and used to reconstruct aggregate state.
 */
public abstract class AggregateRoot {
    
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();
    private Long version = 0L;
    
    /**
     * Add a domain event to the list of uncommitted events
     * 
     * @param event the domain event to add
     */
    protected void addEvent(DomainEvent event) {
        uncommittedEvents.add(event);
        version++;
    }
    
    /**
     * Get all uncommitted events
     * 
     * @return immutable list of uncommitted events
     */
    public List<DomainEvent> getUncommittedEvents() {
        return List.copyOf(uncommittedEvents);
    }
    
    /**
     * Mark all uncommitted events as committed
     * This should be called after events are successfully persisted
     */
    public void markEventsAsCommitted() {
        uncommittedEvents.clear();
    }
    
    /**
     * Get the current version of the aggregate
     * 
     * @return the current version
     */
    public Long getVersion() {
        return version;
    }
    
    /**
     * Set the version of the aggregate
     * This is typically used when reconstructing from events
     * 
     * @param version the version to set
     */
    protected void setVersion(Long version) {
        this.version = version;
    }
    
    /**
     * Check if there are any uncommitted events
     * 
     * @return true if there are uncommitted events, false otherwise
     */
    public boolean hasUncommittedEvents() {
        return !uncommittedEvents.isEmpty();
    }
    
    /**
     * Get the number of uncommitted events
     * 
     * @return the count of uncommitted events
     */
    public int getUncommittedEventCount() {
        return uncommittedEvents.size();
    }
    
    /**
     * Apply an event to the aggregate state
     * This method should be implemented by concrete aggregates
     * to handle state changes based on events
     * 
     * @param event the event to apply
     */
    protected abstract void apply(DomainEvent event);
    
    /**
     * Replay events to reconstruct aggregate state
     * This is used when loading an aggregate from the event store
     * 
     * @param events the events to replay
     */
    public void replayEvents(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            apply(event);
            this.version = event.getVersion();
        }
    }
}