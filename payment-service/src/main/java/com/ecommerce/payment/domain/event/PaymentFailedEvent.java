package com.ecommerce.payment.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when a payment fails
 */
public class PaymentFailedEvent extends DomainEvent {
    
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final String paymentMethod;
    private final String errorCode;
    private final String errorMessage;
    private final String gatewayResponse;
    private final int attemptNumber;
    private final Instant failedAt;
    private final boolean isRetryable;
    
    public PaymentFailedEvent(String paymentId, String orderId, BigDecimal amount, 
                            String currency, String paymentMethod, String errorCode,
                            String errorMessage, String gatewayResponse, int attemptNumber,
                            boolean isRetryable, String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.gatewayResponse = gatewayResponse;
        this.attemptNumber = attemptNumber;
        this.isRetryable = isRetryable;
        this.failedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public PaymentFailedEvent(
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
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("errorMessage") String errorMessage,
            @JsonProperty("gatewayResponse") String gatewayResponse,
            @JsonProperty("attemptNumber") int attemptNumber,
            @JsonProperty("isRetryable") boolean isRetryable,
            @JsonProperty("failedAt") Instant failedAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.gatewayResponse = gatewayResponse;
        this.attemptNumber = attemptNumber;
        this.isRetryable = isRetryable;
        this.failedAt = failedAt;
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
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getGatewayResponse() {
        return gatewayResponse;
    }
    
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    public boolean isRetryable() {
        return isRetryable;
    }
    
    public Instant getFailedAt() {
        return failedAt;
    }
}