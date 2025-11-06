package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when an order payment is completed
 */
public class OrderPaidEvent extends DomainEvent {
    
    private final String paymentId;
    private final BigDecimal paidAmount;
    private final String paymentMethod;
    private final Instant paidAt;
    
    public OrderPaidEvent(String orderId, String paymentId, BigDecimal paidAmount, 
                         String paymentMethod, String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.paymentId = paymentId;
        this.paidAmount = paidAmount;
        this.paymentMethod = paymentMethod;
        this.paidAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderPaidEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("paymentId") String paymentId,
            @JsonProperty("paidAmount") BigDecimal paidAmount,
            @JsonProperty("paymentMethod") String paymentMethod,
            @JsonProperty("paidAt") Instant paidAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.paymentId = paymentId;
        this.paidAmount = paidAmount;
        this.paymentMethod = paymentMethod;
        this.paidAt = paidAt;
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public Instant getPaidAt() {
        return paidAt;
    }
}