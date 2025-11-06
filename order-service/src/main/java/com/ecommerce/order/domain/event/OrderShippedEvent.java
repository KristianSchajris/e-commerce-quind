package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when an order is shipped
 */
public class OrderShippedEvent extends DomainEvent {
    
    private final String trackingNumber;
    private final String carrier;
    private final String shippingAddress;
    private final Instant shippedAt;
    private final Instant estimatedDelivery;
    
    public OrderShippedEvent(String orderId, String trackingNumber, String carrier, 
                           String shippingAddress, Instant estimatedDelivery,
                           String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.shippingAddress = shippingAddress;
        this.shippedAt = Instant.now();
        this.estimatedDelivery = estimatedDelivery;
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderShippedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("trackingNumber") String trackingNumber,
            @JsonProperty("carrier") String carrier,
            @JsonProperty("shippingAddress") String shippingAddress,
            @JsonProperty("shippedAt") Instant shippedAt,
            @JsonProperty("estimatedDelivery") Instant estimatedDelivery) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.shippingAddress = shippingAddress;
        this.shippedAt = shippedAt;
        this.estimatedDelivery = estimatedDelivery;
    }
    
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    public String getCarrier() {
        return carrier;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public Instant getShippedAt() {
        return shippedAt;
    }
    
    public Instant getEstimatedDelivery() {
        return estimatedDelivery;
    }
}