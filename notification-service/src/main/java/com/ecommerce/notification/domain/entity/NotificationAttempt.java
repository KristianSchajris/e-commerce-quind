package com.ecommerce.notification.domain.entity;

import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import com.ecommerce.notification.domain.valueobject.NotificationId;

import java.time.Instant;
import java.util.Objects;

/**
 * Notification Attempt Entity
 * 
 * Entity representing an individual attempt to deliver a notification.
 * Contains attempt-specific information and delivery tracking.
 * Migrated from UUID to Long attempt IDs for improved performance.
 * 
 * Design Patterns Applied:
 * - Entity Pattern: Has identity and mutable state
 * - Value Object Pattern: Uses value objects for properties
 * - Factory Method Pattern: Static factory methods for creation
 * 
 * Business Rules:
 * - Each attempt has a unique Long identifier
 * - Attempts track delivery status transitions
 * - Error information is captured for failed attempts
 * - Delivery channel and provider information is tracked
 */
public class NotificationAttempt {
    
    private final Long attemptId;
    private final NotificationId notificationId;
    private final String deliveryChannel; // EMAIL, SMS, PUSH
    private final String deliveryProvider; // SENDGRID, TWILIO, FCM, etc.
    private DeliveryStatus status;
    private final Instant attemptedAt;
    private Instant sentAt;
    private Instant deliveredAt;
    private String errorCode;
    private String errorMessage;
    private String externalMessageId; // ID from delivery provider
    private final int attemptNumber;
    
    /**
     * Private constructor for NotificationAttempt
     * Use factory methods for creation
     * 
     * @param attemptId unique attempt identifier (Long)
     * @param notificationId notification identifier
     * @param deliveryChannel delivery channel (EMAIL, SMS, PUSH)
     * @param deliveryProvider delivery provider name
     * @param attemptNumber attempt number (1-based)
     */
    private NotificationAttempt(Long attemptId, NotificationId notificationId, String deliveryChannel,
                               String deliveryProvider, int attemptNumber) {
        this.attemptId = validateAttemptId(attemptId);
        this.notificationId = Objects.requireNonNull(notificationId, "Notification ID cannot be null");
        this.deliveryChannel = validateDeliveryChannel(deliveryChannel);
        this.deliveryProvider = Objects.requireNonNull(deliveryProvider, "Delivery provider cannot be null");
        this.attemptNumber = validateAttemptNumber(attemptNumber);
        this.status = DeliveryStatus.PENDING;
        this.attemptedAt = Instant.now();
    }
    
    /**
     * Factory method to create new notification attempt with generated ID
     * 
     * @param attemptId unique attempt identifier (Long)
     * @param notificationId notification identifier
     * @param deliveryChannel delivery channel
     * @param deliveryProvider delivery provider
     * @param attemptNumber attempt number (1-based)
     * @return new NotificationAttempt instance
     */
    public static NotificationAttempt create(Long attemptId, NotificationId notificationId, String deliveryChannel,
                                           String deliveryProvider, int attemptNumber) {
        return new NotificationAttempt(attemptId, notificationId, deliveryChannel, 
                                     deliveryProvider, attemptNumber);
    }
    
    /**
     * Mark attempt as sent
     * 
     * @param externalMessageId message ID from delivery provider
     */
    public void markAsSent(String externalMessageId) {
        if (status != DeliveryStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot mark attempt %s as sent from status %s", attemptId, status)
            );
        }
        
        this.status = DeliveryStatus.SENT;
        this.sentAt = Instant.now();
        this.externalMessageId = externalMessageId;
        this.errorCode = null;
        this.errorMessage = null;
    }
    
    /**
     * Mark attempt as delivered successfully
     */
    public void markAsDelivered() {
        if (status != DeliveryStatus.SENT) {
            throw new IllegalStateException(
                String.format("Cannot mark attempt %s as delivered from status %s", attemptId, status)
            );
        }
        
        this.status = DeliveryStatus.DELIVERED;
        this.deliveredAt = Instant.now();
        this.errorCode = null;
        this.errorMessage = null;
    }
    
    /**
     * Mark attempt as failed
     * 
     * @param errorCode error code from delivery provider
     * @param errorMessage detailed error message
     */
    public void markAsFailed(String errorCode, String errorMessage) {
        if (status.isFinal()) {
            throw new IllegalStateException(
                String.format("Cannot mark attempt %s as failed from final status %s", attemptId, status)
            );
        }
        
        this.status = DeliveryStatus.FAILED;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    
    /**
     * Check if attempt was successful
     * 
     * @return true if attempt was delivered successfully
     */
    public boolean isSuccessful() {
        return status.isSuccessful();
    }
    
    /**
     * Check if attempt failed
     * 
     * @return true if attempt failed
     */
    public boolean isFailed() {
        return status.hasFailed();
    }
    
    /**
     * Check if attempt is still in progress
     * 
     * @return true if attempt is being processed
     */
    public boolean isInProgress() {
        return status.isInProgress();
    }
    
    /**
     * Get delivery duration in milliseconds
     * 
     * @return delivery duration, or null if not delivered
     */
    public Long getDeliveryDurationMs() {
        if (deliveredAt == null) {
            return null;
        }
        return deliveredAt.toEpochMilli() - attemptedAt.toEpochMilli();
    }
    
    /**
     * Get send duration in milliseconds
     * 
     * @return send duration, or null if not sent
     */
    public Long getSendDurationMs() {
        if (sentAt == null) {
            return null;
        }
        return sentAt.toEpochMilli() - attemptedAt.toEpochMilli();
    }
    
    /**
     * Check if this is the first attempt
     * 
     * @return true if attempt number is 1
     */
    public boolean isFirstAttempt() {
        return attemptNumber == 1;
    }
    
    /**
     * Check if this is a retry attempt
     * 
     * @return true if attempt number is greater than 1
     */
    public boolean isRetryAttempt() {
        return attemptNumber > 1;
    }
    
    /**
     * Compare this attempt with another for ordering by attempt ID
     * 
     * @param other NotificationAttempt to compare with
     * @return negative, zero, or positive as this attempt ID is less than, equal to, or greater than the other
     */
    public int compareById(NotificationAttempt other) {
        Objects.requireNonNull(other, "Cannot compare with null NotificationAttempt");
        return this.attemptId.compareTo(other.attemptId);
    }
    
    /**
     * Compare this attempt with another for ordering by attempt number
     * 
     * @param other NotificationAttempt to compare with
     * @return negative, zero, or positive as this attempt number is less than, equal to, or greater than the other
     */
    public int compareByAttemptNumber(NotificationAttempt other) {
        Objects.requireNonNull(other, "Cannot compare with null NotificationAttempt");
        return Integer.compare(this.attemptNumber, other.attemptNumber);
    }
    
    /**
     * Check if error is retryable
     * 
     * @return true if error can be retried
     */
    public boolean hasRetryableError() {
        if (errorCode == null) {
            return false;
        }
        
        return switch (errorCode) {
            case "NETWORK_ERROR", "TIMEOUT", "RATE_LIMITED", "SERVICE_UNAVAILABLE" -> true;
            case "INVALID_EMAIL", "INVALID_PHONE", "BLOCKED_RECIPIENT", "UNSUBSCRIBED" -> false;
            default -> false;
        };
    }
    
    /**
     * Check if delivery channel is email
     * 
     * @return true if email delivery
     */
    public boolean isEmailDelivery() {
        return "EMAIL".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Check if delivery channel is SMS
     * 
     * @return true if SMS delivery
     */
    public boolean isSmsDelivery() {
        return "SMS".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Check if delivery channel is push notification
     * 
     * @return true if push notification delivery
     */
    public boolean isPushDelivery() {
        return "PUSH".equalsIgnoreCase(deliveryChannel);
    }
    
    /**
     * Validate attempt ID
     * 
     * @param attemptId attempt ID to validate
     * @return validated attempt ID
     * @throws IllegalArgumentException if attempt ID is invalid
     */
    private Long validateAttemptId(Long attemptId) {
        Objects.requireNonNull(attemptId, "Attempt ID cannot be null");
        if (attemptId <= 0) {
            throw new IllegalArgumentException("Attempt ID must be positive: " + attemptId);
        }
        return attemptId;
    }
    
    /**
     * Validate delivery channel
     * 
     * @param channel delivery channel to validate
     * @return validated delivery channel
     * @throws IllegalArgumentException if channel is invalid
     */
    private String validateDeliveryChannel(String channel) {
        Objects.requireNonNull(channel, "Delivery channel cannot be null");
        String upperChannel = channel.toUpperCase();
        
        return switch (upperChannel) {
            case "EMAIL", "SMS", "PUSH" -> upperChannel;
            default -> throw new IllegalArgumentException("Invalid delivery channel: " + channel);
        };
    }
    
    /**
     * Validate attempt number
     * 
     * @param attemptNumber attempt number to validate
     * @return validated attempt number
     * @throws IllegalArgumentException if attempt number is invalid
     */
    private int validateAttemptNumber(int attemptNumber) {
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("Attempt number must be positive: " + attemptNumber);
        }
        if (attemptNumber > 10) {
            throw new IllegalArgumentException("Attempt number cannot exceed 10: " + attemptNumber);
        }
        return attemptNumber;
    }
    
    // Getters
    
    public Long getAttemptId() {
        return attemptId;
    }
    
    public NotificationId getNotificationId() {
        return notificationId;
    }
    
    public String getDeliveryChannel() {
        return deliveryChannel;
    }
    
    public String getDeliveryProvider() {
        return deliveryProvider;
    }
    
    public DeliveryStatus getStatus() {
        return status;
    }
    
    public Instant getAttemptedAt() {
        return attemptedAt;
    }
    
    public Instant getSentAt() {
        return sentAt;
    }
    
    public Instant getDeliveredAt() {
        return deliveredAt;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getExternalMessageId() {
        return externalMessageId;
    }
    
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        NotificationAttempt that = (NotificationAttempt) obj;
        return Objects.equals(attemptId, that.attemptId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(attemptId);
    }
    
    @Override
    public String toString() {
        return String.format("NotificationAttempt{attemptId=%s, notificationId=%s, channel=%s, attemptNumber=%d, status=%s}",
            attemptId, notificationId, deliveryChannel, attemptNumber, status);
    }
}