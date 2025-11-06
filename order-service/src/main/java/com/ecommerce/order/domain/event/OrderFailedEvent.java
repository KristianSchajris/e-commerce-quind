package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when an order fails due to an irrecoverable error
 */
public class OrderFailedEvent extends DomainEvent {
    
    private final String failureReason;
    private final String errorCode;
    private final String failureStage;
    private final Instant failedAt;
    
    public OrderFailedEvent(String orderId, String failureReason, String errorCode, 
                          String failureStage, String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.failureReason = failureReason;
        this.errorCode = errorCode;
        this.failureStage = failureStage;
        this.failedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderFailedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("failureReason") String failureReason,
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("failureStage") String failureStage,
            @JsonProperty("failedAt") Instant failedAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.failureReason = failureReason;
        this.errorCode = errorCode;
        this.failureStage = failureStage;
        this.failedAt = failedAt;
    }
    
    public String getFailureReason() {
        return failureReason;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getFailureStage() {
        return failureStage;
    }
    
    public Instant getFailedAt() {
        return failedAt;
    }
}