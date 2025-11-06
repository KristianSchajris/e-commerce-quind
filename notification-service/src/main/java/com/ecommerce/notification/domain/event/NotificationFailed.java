package com.ecommerce.notification.domain.event;

import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import com.ecommerce.notification.domain.valueobject.RecipientInfo;

import java.util.Objects;

/**
 * Notification Failed Domain Event
 * 
 * Event published when a notification delivery has failed.
 * Indicates that the notification could not be delivered and may require retry or escalation.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers retry logic or escalation workflows
 * - Enables error tracking and monitoring
 * - Provides audit trail for delivery failures
 */
public class NotificationFailed extends DomainEvent {
    
    private final NotificationId notificationId;
    private final NotificationType notificationType;
    private final RecipientInfo recipient;
    private final String deliveryChannel;
    private final String deliveryProvider;
    private final String errorCode;
    private final String errorMessage;
    private final int attemptNumber;
    private final boolean canRetry;
    
    /**
     * Constructor for NotificationFailed event
     * 
     * @param notificationId unique notification identifier
     * @param notificationType type of notification
     * @param recipient recipient information
     * @param deliveryChannel delivery channel that failed
     * @param deliveryProvider delivery provider that failed
     * @param errorCode error code from delivery provider
     * @param errorMessage detailed error message
     * @param attemptNumber attempt number that failed
     * @param canRetry whether notification can be retried
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public NotificationFailed(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String deliveryChannel,
            String deliveryProvider,
            String errorCode,
            String errorMessage,
            int attemptNumber,
            boolean canRetry,
            String correlationId,
            String causationId,
            int version) {
        super(notificationId.toString(), correlationId, "system", Long.valueOf(version));
        
        this.notificationId = Objects.requireNonNull(notificationId, "Notification ID cannot be null");
        this.notificationType = Objects.requireNonNull(notificationType, "Notification type cannot be null");
        this.recipient = Objects.requireNonNull(recipient, "Recipient cannot be null");
        this.deliveryChannel = Objects.requireNonNull(deliveryChannel, "Delivery channel cannot be null");
        this.deliveryProvider = Objects.requireNonNull(deliveryProvider, "Delivery provider cannot be null");
        this.errorCode = Objects.requireNonNull(errorCode, "Error code cannot be null");
        this.errorMessage = Objects.requireNonNull(errorMessage, "Error message cannot be null");
        this.attemptNumber = validateAttemptNumber(attemptNumber);
        this.canRetry = canRetry;
        
        if (deliveryChannel.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery channel cannot be empty");
        }
        
        if (deliveryProvider.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery provider cannot be empty");
        }
        
        if (errorCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Error code cannot be empty");
        }
        
        if (errorMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("Error message cannot be empty");
        }
    }
    
    /**
     * Factory method for creating NotificationFailed event
     * 
     * @param notificationId notification identifier
     * @param notificationType notification type
     * @param recipient recipient information
     * @param deliveryChannel delivery channel
     * @param deliveryProvider delivery provider
     * @param errorCode error code
     * @param errorMessage error message
     * @param attemptNumber attempt number
     * @param canRetry whether retry is possible
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return NotificationFailed event
     */
    public static NotificationFailed of(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String deliveryChannel,
            String deliveryProvider,
            String errorCode,
            String errorMessage,
            int attemptNumber,
            boolean canRetry,
            String correlationId,
            String causationId) {
        return new NotificationFailed(notificationId, notificationType, recipient, 
            deliveryChannel, deliveryProvider, errorCode, errorMessage, attemptNumber, 
            canRetry, correlationId, causationId, 1);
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
     * Get delivery channel that failed
     * 
     * @return delivery channel
     */
    public String getDeliveryChannel() {
        return deliveryChannel;
    }
    
    /**
     * Get delivery provider that failed
     * 
     * @return delivery provider
     */
    public String getDeliveryProvider() {
        return deliveryProvider;
    }
    
    /**
     * Get error code
     * 
     * @return error code from delivery provider
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get error message
     * 
     * @return detailed error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Get attempt number that failed
     * 
     * @return attempt number
     */
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    /**
     * Check if notification can be retried
     * 
     * @return true if retry is possible
     */
    public boolean canRetry() {
        return canRetry;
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
     * Check if failure is due to invalid recipient
     * 
     * @return true if invalid recipient error
     */
    public boolean isInvalidRecipient() {
        return "INVALID_EMAIL".equals(errorCode) || "INVALID_PHONE".equals(errorCode);
    }
    
    /**
     * Check if failure is due to blocked recipient
     * 
     * @return true if blocked recipient error
     */
    public boolean isBlockedRecipient() {
        return "BLOCKED_RECIPIENT".equals(errorCode) || "UNSUBSCRIBED".equals(errorCode);
    }
    
    /**
     * Check if failure is due to network/provider issues
     * 
     * @return true if network/provider error
     */
    public boolean isNetworkError() {
        return "NETWORK_ERROR".equals(errorCode) || "SERVICE_UNAVAILABLE".equals(errorCode) || 
               "TIMEOUT".equals(errorCode);
    }
    
    /**
     * Check if failure is due to rate limiting
     * 
     * @return true if rate limited error
     */
    public boolean isRateLimited() {
        return "RATE_LIMITED".equals(errorCode);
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
        return String.format("NotificationFailed{notificationId=%s, type=%s, channel=%s, errorCode='%s', attemptNumber=%d, canRetry=%s, correlationId='%s'}",
            notificationId, notificationType, deliveryChannel, errorCode, attemptNumber, canRetry, getCorrelationId());
    }
}