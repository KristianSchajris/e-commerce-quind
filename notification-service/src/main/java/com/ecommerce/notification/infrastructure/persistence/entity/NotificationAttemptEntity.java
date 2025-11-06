package com.ecommerce.notification.infrastructure.persistence.entity;

import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * Notification Attempt Entity
 * 
 * Embedded document entity for notification attempt persistence.
 * Maps domain notification attempt entity to database representation.
 * Migrated from String to Long attempt IDs for improved performance.
 * 
 * Infrastructure Layer:
 * - Database entity representation
 * - MongoDB embedded document
 * - Persistence concerns
 */
public class NotificationAttemptEntity {
    
    @Field("attempt_id")
    private Long attemptId;
    
    @Field("attempt_number")
    private int attemptNumber;
    
    @Field("channel")
    private String channel;
    
    @Field("provider")
    private String provider;
    
    @Field("status")
    private DeliveryStatus status;
    
    @Field("external_message_id")
    private String externalMessageId;
    
    @Field("error_code")
    private String errorCode;
    
    @Field("error_message")
    private String errorMessage;
    
    @Field("attempted_at")
    private LocalDateTime attemptedAt;
    
    @Field("delivered_at")
    private LocalDateTime deliveredAt;
    
    @Field("processing_time_ms")
    private int processingTimeMs;
    
    @Field("correlation_id")
    private String correlationId;
    
    // Constructors
    public NotificationAttemptEntity() {}
    
    public NotificationAttemptEntity(Long attemptId, int attemptNumber, String channel, String provider,
                                   DeliveryStatus status, String externalMessageId, String errorCode,
                                   String errorMessage, LocalDateTime attemptedAt, LocalDateTime deliveredAt,
                                   int processingTimeMs, String correlationId) {
        this.attemptId = attemptId;
        this.attemptNumber = attemptNumber;
        this.channel = channel;
        this.provider = provider;
        this.status = status;
        this.externalMessageId = externalMessageId;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.attemptedAt = attemptedAt;
        this.deliveredAt = deliveredAt;
        this.processingTimeMs = processingTimeMs;
        this.correlationId = correlationId;
    }
    
    // Getters and Setters
    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }
    
    public int getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(int attemptNumber) { this.attemptNumber = attemptNumber; }
    
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    
    public String getExternalMessageId() { return externalMessageId; }
    public void setExternalMessageId(String externalMessageId) { this.externalMessageId = externalMessageId; }
    
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(LocalDateTime attemptedAt) { this.attemptedAt = attemptedAt; }
    
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
    
    public int getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(int processingTimeMs) { this.processingTimeMs = processingTimeMs; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}