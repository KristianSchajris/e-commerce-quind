package com.ecommerce.notification.domain.event;

import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import com.ecommerce.notification.domain.valueobject.RecipientInfo;

import java.util.Objects;

/**
 * Notification Sent Domain Event
 * 
 * Event published when a notification has been successfully sent to a delivery channel.
 * Indicates that the notification is in transit to the recipient.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Tracks notification delivery progress
 * - Enables delivery confirmation workflows
 * - Provides audit trail for notification delivery
 */
public class NotificationSent extends DomainEvent {
    
    private final NotificationId notificationId;
    private final NotificationType notificationType;
    private final RecipientInfo recipient;
    private final String deliveryChannel;
    private final String deliveryProvider;
    private final String externalMessageId;
    private final int attemptNumber;
    
    /**
     * Constructor for NotificationSent event
     * 
     * @param notificationId unique notification identifier
     * @param notificationType type of notification
     * @param recipient recipient information
     * @param deliveryChannel delivery channel used
     * @param deliveryProvider delivery provider used
     * @param externalMessageId message ID from delivery provider
     * @param attemptNumber attempt number
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public NotificationSent(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String deliveryChannel,
            String deliveryProvider,
            String externalMessageId,
            int attemptNumber,
            String correlationId,
            String causationId,
            int version) {
        super(notificationId.toString(), correlationId, "system", Long.valueOf(version));
        
        this.notificationId = Objects.requireNonNull(notificationId, "Notification ID cannot be null");
        this.notificationType = Objects.requireNonNull(notificationType, "Notification type cannot be null");
        this.recipient = Objects.requireNonNull(recipient, "Recipient cannot be null");
        this.deliveryChannel = Objects.requireNonNull(deliveryChannel, "Delivery channel cannot be null");
        this.deliveryProvider = Objects.requireNonNull(deliveryProvider, "Delivery provider cannot be null");
        this.externalMessageId = Objects.requireNonNull(externalMessageId, "External message ID cannot be null");
        this.attemptNumber = validateAttemptNumber(attemptNumber);
        
        if (deliveryChannel.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery channel cannot be empty");
        }
        
        if (deliveryProvider.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery provider cannot be empty");
        }
        
        if (externalMessageId.trim().isEmpty()) {
            throw new IllegalArgumentException("External message ID cannot be empty");
        }
    }
    
    /**
     * Factory method for creating NotificationSent event
     * 
     * @param notificationId notification identifier
     * @param notificationType notification type
     * @param recipient recipient information
     * @param deliveryChannel delivery channel
     * @param deliveryProvider delivery provider
     * @param externalMessageId external message ID
     * @param attemptNumber attempt number
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return NotificationSent event
     */
    public static NotificationSent of(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String deliveryChannel,
            String deliveryProvider,
            String externalMessageId,
            int attemptNumber,
            String correlationId,
            String causationId) {
        return new NotificationSent(notificationId, notificationType, recipient, 
            deliveryChannel, deliveryProvider, externalMessageId, attemptNumber, 
            correlationId, causationId, 1);
    }
    
    @Override
    public String getAggregateId() {
        return notificationId.toString();
    }
    
    // Removed getAggregateType() as it's not part of the base DomainEvent interface
    
    /**
     * Get notification identifier
     * 
     * @return notification ID
     */
    public NotificationId getNotificationId() {
        return notificationId;
    }
    
    /**
     * Get notification type
     * 
     * @return notification type
     */
    public NotificationType getNotificationType() {
        return notificationType;
    }
    
    /**
     * Get recipient information
     * 
     * @return recipient info
     */
    public RecipientInfo getRecipient() {
        return recipient;
    }
    
    /**
     * Get delivery channel used
     * 
     * @return delivery channel
     */
    public String getDeliveryChannel() {
        return deliveryChannel;
    }
    
    /**
     * Get delivery provider used
     * 
     * @return delivery provider
     */
    public String getDeliveryProvider() {
        return deliveryProvider;
    }
    
    /**
     * Get external message ID
     * 
     * @return message ID from delivery provider
     */
    public String getExternalMessageId() {
        return externalMessageId;
    }
    
    /**
     * Get attempt number
     * 
     * @return attempt number
     */
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    /**
     * Check if this was the first attempt
     * 
     * @return true if first attempt
     */
    public boolean isFirstAttempt() {
        return attemptNumber == 1;
    }
    
    /**
     * Check if this was a retry attempt
     * 
     * @return true if retry attempt
     */
    public boolean isRetryAttempt() {
        return attemptNumber > 1;
    }
    
    /**
     * Check if notification was sent via email
     * 
     * @return true if email delivery
     */
    public boolean isEmailDelivery() {
        return "EMAIL".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Check if notification was sent via SMS
     * 
     * @return true if SMS delivery
     */
    public boolean isSmsDelivery() {
        return "SMS".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Check if notification was sent via push
     * 
     * @return true if push delivery
     */
    public boolean isPushDelivery() {
        return "PUSH".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Validate attempt number
     * 
     * @param attemptNumber attempt number to validate
     * @return validated attempt number
     */
    private int validateAttemptNumber(int attemptNumber) {
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("Attempt number must be positive: " + attemptNumber);
        }
        return attemptNumber;
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("NotificationSent{notificationId=%s, type=%s, channel=%s, attemptNumber=%d, correlationId='%s'}",
            notificationId, notificationType, deliveryChannel, attemptNumber, getCorrelationId());
    }
}