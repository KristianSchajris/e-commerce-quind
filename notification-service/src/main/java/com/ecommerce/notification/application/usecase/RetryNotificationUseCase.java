package com.ecommerce.notification.application.usecase;

import com.ecommerce.notification.application.dto.NotificationResponse;
import com.ecommerce.notification.application.mapper.NotificationMapper;
import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.service.NotificationService;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.UUID;

/**
 * Retry Notification Use Case
 * 
 * Application service that orchestrates notification retry operations.
 * Handles retry logic for failed notification deliveries.
 * 
 * Application Layer:
 * - Orchestrates retry operations
 * - Handles business rules for retries
 * - Manages retry policies
 * - Converts between DTOs and domain objects
 */
@Service
public class RetryNotificationUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(RetryNotificationUseCase.class);
    
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;
    // Note: In a real implementation, you would inject a NotificationRepository here
    
    /**
     * Constructor with dependency injection
     */
    public RetryNotificationUseCase(
            NotificationService notificationService,
            NotificationMapper notificationMapper) {
        this.notificationService = Objects.requireNonNull(notificationService, 
            "Notification service cannot be null");
        this.notificationMapper = Objects.requireNonNull(notificationMapper, 
            "Notification mapper cannot be null");
    }
    
    /**
     * Execute notification retry for specific channel
     * 
     * @param notificationId notification identifier
     * @param channel delivery channel to retry
     * @return notification response
     */
    public Mono<NotificationResponse> execute(String notificationId, String channel) {
        logger.info("Retrying notification: {} for channel: {}", notificationId, channel);
        
        return Mono.fromCallable(() -> NotificationId.of(notificationId))
            .flatMap(this::findNotification)
            .flatMap(notification -> retryNotification(notification, channel))
            .map(result -> notificationMapper.toResponse(result.notification(), result.deliveryResult()))
            .doOnSuccess(response -> logger.info("Notification retry completed for notification: {} and channel: {} with status: {}", 
                notificationId, channel, response.status()))
            .doOnError(error -> logger.error("Notification retry failed for notification: {} and channel: {}", 
                notificationId, channel, error));
    }
    
    /**
     * Execute notification retry for all failed channels
     * 
     * @param notificationId notification identifier
     * @return notification response
     */
    public Mono<NotificationResponse> executeForAllFailedChannels(String notificationId) {
        logger.info("Retrying notification: {} for all failed channels", notificationId);
        
        return Mono.fromCallable(() -> NotificationId.of(notificationId))
            .flatMap(this::findNotification)
            .flatMap(this::retryAllFailedChannels)
            .map(result -> notificationMapper.toResponse(result.notification(), result.deliveryResult()))
            .doOnSuccess(response -> logger.info("Notification retry completed for notification: {} with status: {}", 
                notificationId, response.status()))
            .doOnError(error -> logger.error("Notification retry failed for notification: {}", 
                notificationId, error));
    }
    
    /**
     * Retry notification for specific channel
     * 
     * @param notification notification to retry
     * @param channel delivery channel
     * @return retry result
     */
    private Mono<NotificationRetryResult> retryNotification(Notification notification, String channel) {
        String correlationId = generateCorrelationId();
        
        return notificationService.retryNotification(notification, channel, correlationId)
            .map(channelResult -> {
                // Create a delivery result with just this channel
                NotificationService.NotificationDeliveryResult deliveryResult = 
                    new NotificationService.NotificationDeliveryResult(notification.getNotificationId());
                deliveryResult.addChannelResult(channel, channelResult);
                
                // Update notification status based on retry result
                updateNotificationStatusAfterRetry(notification, deliveryResult);
                
                return new NotificationRetryResult(notification, deliveryResult);
            })
            .onErrorResume(error -> {
                logger.error("Notification retry failed for notification: {} and channel: {}", 
                    notification.getNotificationId(), channel, error);
                
                // Return the notification in its current state
                return Mono.just(new NotificationRetryResult(
                    notification, 
                    new NotificationService.NotificationDeliveryResult(notification.getNotificationId())
                ));
            });
    }
    
    /**
     * Retry notification for all failed channels
     * 
     * @param notification notification to retry
     * @return retry result
     */
    private Mono<NotificationRetryResult> retryAllFailedChannels(Notification notification) {
        String correlationId = generateCorrelationId();
        
        // Get failed channels from notification attempts
        String[] failedChannels = notification.getFailedAttempts().stream()
            .map(attempt -> "EMAIL") // Simplified - using default channel
            .distinct()
            .toArray(String[]::new);
        
        if (failedChannels.length == 0) {
            logger.info("No failed channels to retry for notification: {}", notification.getNotificationId());
            return Mono.just(new NotificationRetryResult(
                notification, 
                new NotificationService.NotificationDeliveryResult(notification.getNotificationId())
            ));
        }
        
        return notificationService.sendNotification(notification, correlationId)
            .map(deliveryResult -> {
                // Update notification status based on retry results
                updateNotificationStatusAfterRetry(notification, deliveryResult);
                
                return new NotificationRetryResult(notification, deliveryResult);
            })
            .onErrorResume(error -> {
                logger.error("Notification retry failed for notification: {}", 
                    notification.getNotificationId(), error);
                
                // Return the notification in its current state
                return Mono.just(new NotificationRetryResult(
                    notification, 
                    new NotificationService.NotificationDeliveryResult(notification.getNotificationId())
                ));
            });
    }
    
    /**
     * Update notification status after retry
     * 
     * @param notification notification to update
     * @param deliveryResult delivery results
     */
    private void updateNotificationStatusAfterRetry(Notification notification, 
                                                  NotificationService.NotificationDeliveryResult deliveryResult) {
        if (deliveryResult.hasAnySuccess()) {
            // Status is managed internally by the notification aggregate
            logger.info("Retry completed for notification: {}", notification.getNotificationId());
        } else {
            // All channels still failed
            logger.warn("All retry attempts failed for notification: {}", notification.getNotificationId());
        }
    }
    
    /**
     * Find notification by notification ID
     * 
     * @param notificationId notification identifier
     * @return notification domain object
     */
    private Mono<Notification> findNotification(NotificationId notificationId) {
        // TODO: Implement repository call when persistence layer is available
        // return notificationRepository.findById(notificationId);
        
        // For now, return empty to indicate not found
        return Mono.error(new GetNotificationUseCase.NotificationNotFoundException(
            "Notification not found with ID: " + notificationId.value()));
    }
    
    /**
     * Generate correlation ID for tracing
     * 
     * @return unique correlation ID
     */
    private String generateCorrelationId() {
        return "RETRY_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Notification Retry Result
     * 
     * Internal result object for notification retry
     */
    private record NotificationRetryResult(
        Notification notification,
        NotificationService.NotificationDeliveryResult deliveryResult
    ) {}
}