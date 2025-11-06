package com.ecommerce.notification.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Domain event fired when a notification is successfully sent
 */
public class NotificationSentEvent extends DomainEvent {
    
    private final String orderId;
    private final String paymentId;
    private final String notificationType;
    private final String channel;
    private final String recipient;
    private final String externalId;
    private final String provider;
    private final Instant sentAt;
    private final long processingTimeMs;
    
    public NotificationSentEvent(String notificationId, String orderId, String paymentId,
                               String notificationType, String channel, String recipient,
                               String externalId, String provider, long processingTimeMs,
                               String correlationId, String userId, Long version) {
        super(notificationId, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.externalId = externalId;
        this.provider = provider;
        this.processingTimeMs = processingTimeMs;
        this.sentAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public NotificationSentEvent(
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
            @JsonProperty("externalId") String externalId,
            @JsonProperty("provider") String provider,
            @JsonProperty("sentAt") Instant sentAt,
            @JsonProperty("processingTimeMs") long processingTimeMs) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.externalId = externalId;
        this.provider = provider;
        this.sentAt = sentAt;
        this.processingTimeMs = processingTimeMs;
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
    
    public String getExternalId() {
        return externalId;
    }
    
    public String getProvider() {
        return provider;
    }
    
    public Instant getSentAt() {
        return sentAt;
    }
    
    public long getProcessingTimeMs() {
        return processingTimeMs;
    }
}