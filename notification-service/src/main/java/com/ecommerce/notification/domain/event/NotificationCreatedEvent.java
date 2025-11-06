package com.ecommerce.notification.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Map;

/**
 * Domain event fired when a notification is created
 */
public class NotificationCreatedEvent extends DomainEvent {
    
    private final String orderId;
    private final String paymentId;
    private final String notificationType;
    private final String channel;
    private final String recipient;
    private final String subject;
    private final String content;
    private final Map<String, String> metadata;
    private final Instant createdAt;
    
    public NotificationCreatedEvent(String notificationId, String orderId, String paymentId,
                                  String notificationType, String channel, String recipient,
                                  String subject, String content, Map<String, String> metadata,
                                  String correlationId, String userId, Long version) {
        super(notificationId, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
        this.createdAt = Instant.now();
    }
    
    // Constructor for deserialization
    @JsonCreator
    public NotificationCreatedEvent(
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
            @JsonProperty("subject") String subject,
            @JsonProperty("content") String content,
            @JsonProperty("metadata") Map<String, String> metadata,
            @JsonProperty("createdAt") Instant createdAt) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.notificationType = notificationType;
        this.channel = channel;
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
        this.createdAt = createdAt;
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
    
    public String getSubject() {
        return subject;
    }
    
    public String getContent() {
        return content;
    }
    
    public Map<String, String> getMetadata() {
        return metadata;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
}