package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when an order is confirmed (inventory validated)
 */
public class OrderConfirmedEvent extends DomainEvent {
    
    private final String inventoryReservationId;
    private final Instant confirmedAt;
    
    public OrderConfirmedEvent(String orderId, String inventoryReservationId, 
                             String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.inventoryReservationId = inventoryReservationId;
        this.confirmedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderConfirmedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("inventoryReservationId") String inventoryReservationId,
            @JsonProperty("confirmedAt") Instant confirmedAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.inventoryReservationId = inventoryReservationId;
        this.confirmedAt = confirmedAt;
    }
    
    public String getInventoryReservationId() {
        return inventoryReservationId;
    }
    
    public Instant getConfirmedAt() {
        return confirmedAt;
    }
}