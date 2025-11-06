package com.ecommerce.notification.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when a notification fails to be sent
 */
public class NotificationFailedEvent extends DomainEvent {
    
    private final String orderId;
    private final String paymentId;
    private final String notificationType;
    private final String channel;
    private final String recipient;
    private final String errorCode;
    private final String errorMessage;
    private final String provider;
    private final int attemptNumber;
    private final boolean isRetryable;
    private final Instant failedAt;
    private final Instant nextRetryAt;
    
    public NotificationFailedEvent(String notificationId, String orderId, String paymentId,
                                 String notificationType, String channel, String recipient,
                                 String errorCode, String errorMessage, String provider,
                                 int attemptNumber, boolean isRetryable, Instant nextRetryAt,
                                 String correlationId, String userId, Long version) {
        super(notificationId, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.provider = provider;
        this.attemptNumber = attemptNumber;
        this.isRetryable = isRetryable;
        this.nextRetryAt = nextRetryAt;
        this.failedAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public NotificationFailedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("orderId") String orderId,
            @JsonProperty("paymentId") String paymentId,
            @JsonProperty("notificationType") String notificationType,
            @JsonProperty("channel") String channel,
            @JsonProperty("recipient") String recipient,
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("errorMessage") String errorMessage,
            @JsonProperty("provider") String provider,
            @JsonProperty("attemptNumber") int attemptNumber,
            @JsonProperty("isRetryable") boolean isRetryable,
            @JsonProperty("failedAt") Instant failedAt,
            @JsonProperty("nextRetryAt") Instant nextRetryAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.provider = provider;
        this.attemptNumber = attemptNumber;
        this.isRetryable = isRetryable;
        this.failedAt = failedAt;
        this.nextRetryAt = nextRetryAt;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public String getNotificationType() {
        return notificationType;
    }
    
    public String getChannel() {
        return channel;
    }
    
    public String getRecipient() {
        return recipient;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getProvider() {
        return provider;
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
    
    public Instant getNextRetryAt() {
        return nextRetryAt;
    }
}