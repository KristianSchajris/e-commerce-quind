package com.ecommerce.payment.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Domain event fired when fraud is detected in a payment
 */
public class FraudDetectedEvent extends DomainEvent {
    
    private final String orderId;
    private final BigDecimal amount;
    private final String paymentMethod;
    private final String riskLevel;
    private final List<String> fraudIndicators;
    private final String fraudScore;
    private final String actionTaken;
    private final Instant detectedAt;
    
    public FraudDetectedEvent(String paymentId, String orderId, BigDecimal amount, 
                            String paymentMethod, String riskLevel, List<String> fraudIndicators,
                            String fraudScore, String actionTaken,
                            String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.riskLevel = riskLevel;
        this.fraudIndicators = List.copyOf(fraudIndicators);
        this.fraudScore = fraudScore;
        this.actionTaken = actionTaken;
        this.detectedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public FraudDetectedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("orderId") String orderId,
            @JsonProperty("amount") BigDecimal amount,
            @JsonProperty("paymentMethod") String paymentMethod,
            @JsonProperty("riskLevel") String riskLevel,
            @JsonProperty("fraudIndicators") List<String> fraudIndicators,
            @JsonProperty("fraudScore") String fraudScore,
            @JsonProperty("actionTaken") String actionTaken,
            @JsonProperty("detectedAt") Instant detectedAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.riskLevel = riskLevel;
        this.fraudIndicators = fraudIndicators != null ? List.copyOf(fraudIndicators) : List.of();
        this.fraudScore = fraudScore;
        this.actionTaken = actionTaken;
        this.detectedAt = detectedAt;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public List<String> getFraudIndicators() {
        return fraudIndicators;
    }
    
    public String getFraudScore() {
        return fraudScore;
    }
    
    public String getActionTaken() {
        return actionTaken;
    }
    
    public Instant getDetectedAt() {
        return detectedAt;
    }
}