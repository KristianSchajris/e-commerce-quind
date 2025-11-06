package com.ecommerce.notification.application.service;

import com.ecommerce.notification.application.dto.NotificationQueryResponse;
import com.ecommerce.notification.application.dto.NotificationResponse;
import com.ecommerce.notification.application.dto.SendNotificationRequest;
import com.ecommerce.notification.application.usecase.GetNotificationUseCase;
import com.ecommerce.notification.application.usecase.RetryNotificationUseCase;
import com.ecommerce.notification.application.usecase.SendNotificationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Notification Application Service
 * 
 * Main application service that coordinates notification operations.
 * Acts as a facade for all notification-related use cases.
 * 
 * Application Layer:
 * - Provides unified interface for notification operations
 * - Coordinates between different use cases
 * - Handles cross-cutting concerns like logging and validation
 * - Manages transaction boundaries
 */
@Service
public class NotificationApplicationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationApplicationService.class);
    
    private final SendNotificationUseCase sendNotificationUseCase;
    private final GetNotificationUseCase getNotificationUseCase;
    private final RetryNotificationUseCase retryNotificationUseCase;
    
    /**
     * Constructor with dependency injection
     */
    public NotificationApplicationService(
            SendNotificationUseCase sendNotificationUseCase,
            GetNotificationUseCase getNotificationUseCase,
            RetryNotificationUseCase retryNotificationUseCase) {
        this.sendNotificationUseCase = Objects.requireNonNull(sendNotificationUseCase, 
            "Send notification use case cannot be null");
        this.getNotificationUseCase = Objects.requireNonNull(getNotificationUseCase, 
            "Get notification use case cannot be null");
        this.retryNotificationUseCase = Objects.requireNonNull(retryNotificationUseCase, 
            "Retry notification use case cannot be null");
    }
    
    /**
     * Send a notification
     * 
     * @param request notification sending request
     * @return notification response
     */
    public Mono<NotificationResponse> sendNotification(SendNotificationRequest request) {
        logger.info("Processing notification request for recipient: {}", request.recipientEmail());
        
        return validateSendRequest(request)
            .then(sendNotificationUseCase.execute(request))
            .doOnSuccess(response -> logger.info("Notification request processed successfully for recipient: {} with status: {}", 
                request.recipientEmail(), response.status()))
            .doOnError(error -> logger.error("Notification request processing failed for recipient: {}", 
                request.recipientEmail(), error));
    }
    
    /**
     * Get notification information by notification ID
     * 
     * @param notificationId notification identifier
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> getNotification(String notificationId) {
        logger.info("Retrieving notification information for notification ID: {}", notificationId);
        
        return validateNotificationId(notificationId)
            .then(getNotificationUseCase.execute(notificationId))
            .doOnSuccess(response -> logger.info("Notification information retrieved successfully for notification ID: {}", 
                notificationId))
            .doOnError(error -> logger.error("Failed to retrieve notification information for notification ID: {}", 
                notificationId, error));
    }
    
    /**
     * Get notification information by order ID
     * 
     * @param orderId order identifier
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> getNotificationByOrderId(String orderId) {
        logger.info("Retrieving notification information for order ID: {}", orderId);
        
        return validateOrderId(orderId)
            .then(getNotificationUseCase.executeByOrderId(orderId))
            .doOnSuccess(response -> logger.info("Notification information retrieved successfully for order ID: {}", 
                orderId))
            .doOnError(error -> logger.error("Failed to retrieve notification information for order ID: {}", 
                orderId, error));
    }
    
    /**
     * Get notification information by recipient email
     * 
     * @param recipientEmail recipient email
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> getNotificationByRecipientEmail(String recipientEmail) {
        logger.info("Retrieving notification information for recipient email: {}", recipientEmail);
        
        return validateRecipientEmail(recipientEmail)
            .then(getNotificationUseCase.executeByRecipientEmail(recipientEmail))
            .doOnSuccess(response -> logger.info("Notification information retrieved successfully for recipient email: {}", 
                recipientEmail))
            .doOnError(error -> logger.error("Failed to retrieve notification information for recipient email: {}", 
                recipientEmail, error));
    }
    
    /**
     * Retry notification delivery for specific channel
     * 
     * @param notificationId notification identifier
     * @param channel delivery channel
     * @return notification response
     */
    public Mono<NotificationResponse> retryNotification(String notificationId, String channel) {
        logger.info("Retrying notification: {} for channel: {}", notificationId, channel);
        
        return validateNotificationId(notificationId)
            .then(validateChannel(channel))
            .then(retryNotificationUseCase.execute(notificationId, channel))
            .doOnSuccess(response -> logger.info("Notification retry completed successfully for notification: {} and channel: {} with status: {}", 
                notificationId, channel, response.status()))
            .doOnError(error -> logger.error("Notification retry failed for notification: {} and channel: {}", 
                notificationId, channel, error));
    }
    
    /**
     * Retry notification delivery for all failed channels
     * 
     * @param notificationId notification identifier
     * @return notification response
     */
    public Mono<NotificationResponse> retryNotificationAllChannels(String notificationId) {
        logger.info("Retrying notification: {} for all failed channels", notificationId);
        
        return validateNotificationId(notificationId)
            .then(retryNotificationUseCase.executeForAllFailedChannels(notificationId))
            .doOnSuccess(response -> logger.info("Notification retry completed successfully for notification: {} with status: {}", 
                notificationId, response.status()))
            .doOnError(error -> logger.error("Notification retry failed for notification: {}", 
                notificationId, error));
    }
    
    /**
     * Validate notification sending request
     * 
     * @param request notification request to validate
     * @return validation result
     */
    private Mono<Void> validateSendRequest(SendNotificationRequest request) {
        return Mono.fromRunnable(() -> {
            if (request == null) {
                throw new IllegalArgumentException("Notification request cannot be null");
            }
            // Additional validation is handled by the record constructor
        });
    }
    
    /**
     * Validate notification ID
     * 
     * @param notificationId notification ID to validate
     * @return validation result
     */
    private Mono<Void> validateNotificationId(String notificationId) {
        return Mono.fromRunnable(() -> {
            if (notificationId == null || notificationId.trim().isEmpty()) {
                throw new IllegalArgumentException("Notification ID cannot be null or empty");
            }
        });
    }
    
    /**
     * Validate order ID
     * 
     * @param orderId order ID to validate
     * @return validation result
     */
    private Mono<Void> validateOrderId(String orderId) {
        return Mono.fromRunnable(() -> {
            if (orderId == null || orderId.trim().isEmpty()) {
                throw new IllegalArgumentException("Order ID cannot be null or empty");
            }
        });
    }
    
    /**
     * Validate recipient email
     * 
     * @param recipientEmail recipient email to validate
     * @return validation result
     */
    private Mono<Void> validateRecipientEmail(String recipientEmail) {
        return Mono.fromRunnable(() -> {
            if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
                throw new IllegalArgumentException("Recipient email cannot be null or empty");
            }
            if (!recipientEmail.contains("@")) {
                throw new IllegalArgumentException("Invalid email format");
            }
        });
    }
    
    /**
     * Validate delivery channel
     * 
     * @param channel delivery channel to validate
     * @return validation result
     */
    private Mono<Void> validateChannel(String channel) {
        return Mono.fromRunnable(() -> {
            if (channel == null || channel.trim().isEmpty()) {
                throw new IllegalArgumentException("Delivery channel cannot be null or empty");
            }
            
            String upperChannel = channel.toUpperCase();
            if (!upperChannel.equals("EMAIL") && !upperChannel.equals("SMS") && !upperChannel.equals("PUSH")) {
                throw new IllegalArgumentException("Invalid delivery channel: " + channel);
            }
        });
    }
}