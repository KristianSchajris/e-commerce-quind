package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when an order is cancelled
 */
public class OrderCancelledEvent extends DomainEvent {
    
    private final String reason;
    private final String cancelledBy;
    private final Instant cancelledAt;
    
    public OrderCancelledEvent(String orderId, String reason, String cancelledBy,
                             String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.reason = reason;
        this.cancelledBy = cancelledBy;
        this.cancelledAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderCancelledEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("reason") String reason,
            @JsonProperty("cancelledBy") String cancelledBy,
            @JsonProperty("cancelledAt") Instant cancelledAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.reason = reason;
        this.cancelledBy = cancelledBy;
        this.cancelledAt = cancelledAt;
    }
    
    public String getReason() {
        return reason;
    }
    
    public String getCancelledBy() {
        return cancelledBy;
    }
    
    public Instant getCancelledAt() {
        return cancelledAt;
    }
}