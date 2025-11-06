package com.ecommerce.payment.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when a payment is initiated
 */
public class PaymentInitiatedEvent extends DomainEvent {
    
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final String paymentMethod;
    private final String customerId;
    private final Instant initiatedAt;
    
    public PaymentInitiatedEvent(String paymentId, String orderId, BigDecimal amount, 
                               String currency, String paymentMethod, String customerId,
                               String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.customerId = customerId;
        this.initiatedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public PaymentInitiatedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("orderId") String orderId,
            @JsonProperty("amount") BigDecimal amount,
            @JsonProperty("currency") String currency,
            @JsonProperty("paymentMethod") String paymentMethod,
            @JsonProperty("customerId") String customerId,
            @JsonProperty("initiatedAt") Instant initiatedAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.customerId = customerId;
        this.initiatedAt = initiatedAt;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public Instant getInitiatedAt() {
        return initiatedAt;
    }
}