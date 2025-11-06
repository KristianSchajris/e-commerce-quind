package com.ecommerce.payment.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when a payment is successfully processed
 */
public class PaymentProcessedEvent extends DomainEvent {
    
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final String paymentMethod;
    private final String gatewayTransactionId;
    private final String gatewayResponse;
    private final Instant processedAt;
    private final long processingTimeMs;
    
    public PaymentProcessedEvent(String paymentId, String orderId, BigDecimal amount, 
                               String currency, String paymentMethod, String gatewayTransactionId,
                               String gatewayResponse, long processingTimeMs,
                               String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.gatewayTransactionId = gatewayTransactionId;
        this.gatewayResponse = gatewayResponse;
        this.processingTimeMs = processingTimeMs;
        this.processedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public PaymentProcessedEvent(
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
            @JsonProperty("gatewayTransactionId") String gatewayTransactionId,
            @JsonProperty("gatewayResponse") String gatewayResponse,
            @JsonProperty("processedAt") Instant processedAt,
            @JsonProperty("processingTimeMs") long processingTimeMs) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.gatewayTransactionId = gatewayTransactionId;
        this.gatewayResponse = gatewayResponse;
        this.processedAt = processedAt;
        this.processingTimeMs = processingTimeMs;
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
    
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }
    
    public String getGatewayResponse() {
        return gatewayResponse;
    }
    
    public Instant getProcessedAt() {
        return processedAt;
    }
    
    public long getProcessingTimeMs() {
        return processingTimeMs;
    }
}