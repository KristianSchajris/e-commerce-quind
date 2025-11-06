package com.ecommerce.notification.domain.aggregate;

import com.ecommerce.notification.domain.entity.NotificationAttempt;
import com.ecommerce.notification.domain.event.DomainEvent;
import com.ecommerce.notification.domain.event.NotificationFailed;
import com.ecommerce.notification.domain.event.NotificationSent;
import com.ecommerce.notification.domain.valueobject.*;

import java.time.Instant;
import java.util.*;

/**
 * Notification Aggregate Root
 * 
 * Main aggregate for notification delivery domain.
 * Implements business rules, delivery tracking, and event generation.
 * 
 * Design Patterns Applied:
 * - Aggregate Pattern: Consistency boundary for notification operations
 * - State Machine Pattern: Manages delivery status transitions
 * - Domain Event Pattern: Publishes events for state changes
 * - Factory Pattern: Static factory methods for creation
 * 
 * Business Rules:
 * - Notification must have valid recipient information
 * - Delivery attempts are tracked with retry limits
 * - Events are generated for all significant state changes
 * - Idempotency prevents duplicate notifications
 */
public class Notification {
    
    private final NotificationId notificationId;
    private final NotificationType notificationType;
    private final RecipientInfo recipient;
    private final String subject;
    private final String content;
    private final Map<String, String> templateVariables;
    private final Instant createdAt;
    private DeliveryStatus overallStatus;
    private Instant lastModifiedAt;
    private final List<NotificationAttempt> attempts;
    private final List<DomainEvent> domainEvents;
    private int version;
    private final String idempotencyKey;
    
    /**
     * Private constructor for Notification aggregate
     * Use factory methods for creation
     */
    private Notification(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String subject,
            String content,
            Map<String, String> templateVariables,
            String idempotencyKey,
            Instant createdAt) {
        
        this.notificationId = Objects.requireNonNull(notificationId, "Notification ID cannot be null");
        this.notificationType = Objects.requireNonNull(notificationType, "Notification type cannot be null");
        this.recipient = Objects.requireNonNull(recipient, "Recipient cannot be null");
        this.subject = Objects.requireNonNull(subject, "Subject cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.templateVariables = templateVariables != null ? new HashMap<>(templateVariables) : new HashMap<>();
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.overallStatus = DeliveryStatus.PENDING;
        this.lastModifiedAt = createdAt;
        this.attempts = new ArrayList<>();
        this.domainEvents = new ArrayList<>();
        this.version = 1;
        
        validateBusinessRules();
    }
    
    /**
     * Factory method to create new notification
     * 
     * @param notificationId generated notification ID
     * @param notificationType notification type
     * @param recipient recipient information
     * @param subject notification subject
     * @param content notification content
     * @param templateVariables template variables for personalization
     * @param idempotencyKey idempotency key to prevent duplicates
     * @param correlationId correlation ID for tracing
     * @return new Notification instance
     */
    public static Notification create(
            NotificationId notificationId,
            NotificationType notificationType,
            RecipientInfo recipient,
            String subject,
            String content,
            Map<String, String> templateVariables,
            String idempotencyKey,
            String correlationId) {
        
        Instant now = Instant.now();
        
        return new Notification(notificationId, notificationType, recipient, subject, 
                              content, templateVariables, idempotencyKey, now);
    }
    
    /**
     * Send notification via specific delivery channel
     * 
     * @param deliveryChannel delivery channel (EMAIL, SMS, PUSH)
     * @param deliveryProvider delivery provider name
     * @param externalMessageId message ID from delivery provider
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @return true if sending was initiated successfully
     */
    public boolean sendViaChannel(String deliveryChannel, String deliveryProvider, 
                                 String externalMessageId, String correlationId, String causationId) {
        
        if (!notificationType.supportsChannel(deliveryChannel)) {
            throw new IllegalArgumentException(
                String.format("Notification type %s does not support delivery channel %s", 
                    notificationType, deliveryChannel)
            );
        }
        
        if (!canSendViaChannel(deliveryChannel)) {
            return false;
        }
        
        int attemptNumber = getNextAttemptNumber(deliveryChannel);
        // Note: attemptId should be injected via domain service in application layer
        // This is a temporary placeholder - will be fixed when integrating with application services
        Long attemptId = System.currentTimeMillis(); // Temporary - should use AttemptIdFactory
        NotificationAttempt attempt = NotificationAttempt.create(
            attemptId, notificationId, deliveryChannel, deliveryProvider, attemptNumber);
        
        attempt.markAsSent(externalMessageId);
        attempts.add(attempt);
        
        updateOverallStatus();
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Generate NotificationSent event
        NotificationSent event = NotificationSent.of(
            this.notificationId,
            this.notificationType,
            this.recipient,
            deliveryChannel,
            deliveryProvider,
            externalMessageId,
            attemptNumber,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
        return true;
    }
    
    /**
     * Mark delivery as successful for a specific attempt
     * 
     * @param attemptId attempt identifier (Long)
     * @param correlationId correlation ID
     */
    public void markDeliverySuccessful(Long attemptId, String correlationId) {
        NotificationAttempt attempt = findAttemptById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found: " + attemptId);
        }
        
        attempt.markAsDelivered();
        updateOverallStatus();
        this.lastModifiedAt = Instant.now();
        this.version++;
    }
    
    /**
     * Mark delivery as failed for a specific attempt
     * 
     * @param attemptId attempt identifier (Long)
     * @param errorCode error code from delivery provider
     * @param errorMessage detailed error message
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     */
    public void markDeliveryFailed(Long attemptId, String errorCode, String errorMessage, 
                                  String correlationId, String causationId) {
        NotificationAttempt attempt = findAttemptById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found: " + attemptId);
        }
        
        attempt.markAsFailed(errorCode, errorMessage);
        updateOverallStatus();
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        boolean canRetry = canRetryDelivery(attempt.getDeliveryChannel());
        
        // Generate NotificationFailed event
        NotificationFailed event = NotificationFailed.of(
            this.notificationId,
            this.notificationType,
            this.recipient,
            attempt.getDeliveryChannel(),
            attempt.getDeliveryProvider(),
            errorCode,
            errorMessage,
            attempt.getAttemptNumber(),
            canRetry,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Retry delivery via specific channel
     * 
     * @param deliveryChannel delivery channel to retry
     * @param deliveryProvider delivery provider
     * @param correlationId correlation ID
     * @return true if retry was initiated
     */
    public boolean retryDelivery(String deliveryChannel, String deliveryProvider, String correlationId) {
        if (!canRetryDelivery(deliveryChannel)) {
            return false;
        }
        
        int attemptNumber = getNextAttemptNumber(deliveryChannel);
        // Note: attemptId should be injected via domain service in application layer
        // This is a temporary placeholder - will be fixed when integrating with application services
        Long attemptId = System.currentTimeMillis(); // Temporary - should use AttemptIdFactory
        NotificationAttempt retryAttempt = NotificationAttempt.create(
            attemptId, notificationId, deliveryChannel, deliveryProvider, attemptNumber);
        
        attempts.add(retryAttempt);
        
        // Reset overall status to PENDING for retry
        if (overallStatus == DeliveryStatus.FAILED) {
            this.overallStatus = DeliveryStatus.PENDING;
        }
        
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        return true;
    }
    
    /**
     * Check if notification can be sent via specific channel
     * 
     * @param deliveryChannel delivery channel to check
     * @return true if sending is possible
     */
    public boolean canSendViaChannel(String deliveryChannel) {
        return switch (deliveryChannel.toUpperCase()) {
            case "EMAIL" -> recipient.supportsEmailDelivery();
            case "SMS" -> recipient.supportsSmsDelivery();
            case "PUSH" -> true; // Assume push is always available if supported by type
            default -> false;
        };
    }
    
    /**
     * Check if delivery can be retried for specific channel
     * 
     * @param deliveryChannel delivery channel
     * @return true if retry is possible
     */
    public boolean canRetryDelivery(String deliveryChannel) {
        int maxRetries = notificationType.getMaxRetryAttempts();
        long channelAttempts = attempts.stream()
            .filter(attempt -> attempt.getDeliveryChannel().equalsIgnoreCase(deliveryChannel))
            .count();
        
        return channelAttempts < maxRetries;
    }
    
    /**
     * Get next attempt number for specific channel
     * 
     * @param deliveryChannel delivery channel
     * @return next attempt number
     */
    private int getNextAttemptNumber(String deliveryChannel) {
        return (int) attempts.stream()
            .filter(attempt -> attempt.getDeliveryChannel().equalsIgnoreCase(deliveryChannel))
            .count() + 1;
    }
    
    /**
     * Find attempt by ID
     * 
     * @param attemptId attempt identifier (Long)
     * @return notification attempt or null if not found
     */
    private NotificationAttempt findAttemptById(Long attemptId) {
        return attempts.stream()
            .filter(attempt -> attempt.getAttemptId().equals(attemptId))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Update overall delivery status based on attempts
     */
    private void updateOverallStatus() {
        if (attempts.isEmpty()) {
            this.overallStatus = DeliveryStatus.PENDING;
            return;
        }
        
        boolean hasSuccessful = attempts.stream().anyMatch(NotificationAttempt::isSuccessful);
        if (hasSuccessful) {
            this.overallStatus = DeliveryStatus.DELIVERED;
            return;
        }
        
        boolean hasInProgress = attempts.stream().anyMatch(NotificationAttempt::isInProgress);
        if (hasInProgress) {
            this.overallStatus = DeliveryStatus.SENT;
            return;
        }
        
        boolean allFailed = attempts.stream().allMatch(NotificationAttempt::isFailed);
        if (allFailed && !canRetryAnyChannel()) {
            this.overallStatus = DeliveryStatus.FAILED;
            return;
        }
        
        this.overallStatus = DeliveryStatus.PENDING;
    }
    
    /**
     * Check if any delivery channel can be retried
     * 
     * @return true if any channel can be retried
     */
    private boolean canRetryAnyChannel() {
        String[] channels = notificationType.getDeliveryChannels();
        for (String channel : channels) {
            if (canRetryDelivery(channel)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get successful delivery attempts
     * 
     * @return list of successful attempts
     */
    public List<NotificationAttempt> getSuccessfulAttempts() {
        return attempts.stream()
            .filter(NotificationAttempt::isSuccessful)
            .toList();
    }
    
    /**
     * Get failed delivery attempts
     * 
     * @return list of failed attempts
     */
    public List<NotificationAttempt> getFailedAttempts() {
        return attempts.stream()
            .filter(NotificationAttempt::isFailed)
            .toList();
    }
    
    /**
     * Get total number of attempts
     * 
     * @return number of attempts
     */
    public int getAttemptCount() {
        return attempts.size();
    }
    
    /**
     * Check if notification has been delivered successfully
     * 
     * @return true if delivered
     */
    public boolean isDelivered() {
        return overallStatus.isSuccessful();
    }
    
    /**
     * Check if notification delivery has failed permanently
     * 
     * @return true if failed permanently
     */
    public boolean hasFailed() {
        return overallStatus.hasFailed();
    }
    
    /**
     * Check if notification is still being processed
     * 
     * @return true if in progress
     */
    public boolean isInProgress() {
        return overallStatus.isInProgress();
    }
    
    /**
     * Get template variable value
     * 
     * @param key variable key
     * @return variable value or null if not found
     */
    public String getTemplateVariable(String key) {
        return templateVariables.get(key);
    }
    
    /**
     * Validate business rules
     * 
     * @throws IllegalArgumentException if business rules are violated
     */
    private void validateBusinessRules() {
        if (subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        
        if (content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content cannot be empty");
        }
        
        if (subject.length() > 200) {
            throw new IllegalArgumentException("Subject cannot exceed 200 characters");
        }
        
        if (content.length() > 10000) {
            throw new IllegalArgumentException("Content cannot exceed 10000 characters");
        }
    }
    
    /**
     * Add domain event to the aggregate
     * 
     * @param event domain event to add
     */
    private void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    // Getters
    
    public NotificationId getNotificationId() {
        return notificationId;
    }
    
    public NotificationType getNotificationType() {
        return notificationType;
    }
    
    public RecipientInfo getRecipient() {
        return recipient;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public String getContent() {
        return content;
    }
    
    public Map<String, String> getTemplateVariables() {
        return Collections.unmodifiableMap(templateVariables);
    }
    
    public DeliveryStatus getOverallStatus() {
        return overallStatus;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public Instant getLastModifiedAt() {
        return lastModifiedAt;
    }
    
    public List<NotificationAttempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }
    
    public int getVersion() {
        return version;
    }
    
    public String getIdempotencyKey() {
        return idempotencyKey;
    }
    
    /**
     * Get and clear domain events
     * 
     * @return list of domain events
     */
    public List<DomainEvent> getDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }
    
    /**
     * Check if aggregate has uncommitted events
     * 
     * @return true if there are uncommitted events
     */
    public boolean hasUncommittedEvents() {
        return !domainEvents.isEmpty();
    }
    
    /**
     * Mark events as committed (clear them)
     */
    public void markEventsAsCommitted() {
        domainEvents.clear();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Notification that = (Notification) obj;
        return Objects.equals(notificationId, that.notificationId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(notificationId);
    }
    
    @Override
    public String toString() {
        return String.format("Notification{notificationId=%s, type=%s, recipient=%s, status=%s, attempts=%d}",
            notificationId, notificationType, recipient.getFullName(), overallStatus, attempts.size());
    }
}