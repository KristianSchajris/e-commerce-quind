package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain events in the order service
 * 
 * Domain events represent significant business occurrences that other parts
 * of the system might be interested in. They are immutable and contain
 * all necessary information about what happened.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "eventType"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = OrderCreatedEvent.class, name = "OrderCreated"),
    @JsonSubTypes.Type(value = OrderConfirmedEvent.class, name = "OrderConfirmed"),
    @JsonSubTypes.Type(value = OrderCancelledEvent.class, name = "OrderCancelled"),
    @JsonSubTypes.Type(value = OrderFailedEvent.class, name = "OrderFailed"),
    @JsonSubTypes.Type(value = OrderPaidEvent.class, name = "OrderPaid"),
    @JsonSubTypes.Type(value = OrderShippedEvent.class, name = "OrderShipped")
})
public abstract class DomainEvent {
    
    private final String eventId;
    private final String aggregateId;
    private final String eventType;
    private final Instant occurredOn;
    private final String correlationId;
    private final String userId;
    private final Long version;
    
    protected DomainEvent(String aggregateId, String correlationId, String userId, Long version) {
        this.eventId = UUID.randomUUID().toString();
        this.aggregateId = aggregateId;
        this.eventType = this.getClass().getSimpleName();
        this.occurredOn = Instant.now();
        this.correlationId = correlationId;
        this.userId = userId;
        this.version = version;
    }
    
    // Constructor for deserialization
    protected DomainEvent(String eventId, String aggregateId, String eventType, 
                         Instant occurredOn, String correlationId, String userId, Long version) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.occurredOn = occurredOn;
        this.correlationId = correlationId;
        this.userId = userId;
        this.version = version;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public String getAggregateId() {
        return aggregateId;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public Instant getOccurredOn() {
        return occurredOn;
    }
    
    public String getCorrelationId() {
        return correlationId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public Long getVersion() {
        return version;
    }
    
    @Override
    public String toString() {
        return String.format("%s{eventId='%s', aggregateId='%s', version=%d, occurredOn=%s}", 
            eventType, eventId, aggregateId, version, occurredOn);
    }
}