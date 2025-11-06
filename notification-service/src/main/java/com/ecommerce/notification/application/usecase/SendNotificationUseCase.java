package com.ecommerce.notification.application.usecase;

import com.ecommerce.notification.application.dto.NotificationResponse;
import com.ecommerce.notification.application.dto.SendNotificationRequest;
import com.ecommerce.notification.application.mapper.NotificationMapper;
import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.UUID;

/**
 * Send Notification Use Case
 * 
 * Application service that orchestrates notification sending.
 * Coordinates between domain services and handles the complete notification flow.
 * 
 * Application Layer:
 * - Orchestrates business operations
 * - Handles cross-cutting concerns
 * - Manages transaction boundaries
 * - Converts between DTOs and domain objects
 */
@Service
public class SendNotificationUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(SendNotificationUseCase.class);
    
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;
    
    /**
     * Constructor with dependency injection
     */
    public SendNotificationUseCase(
            NotificationService notificationService,
            NotificationMapper notificationMapper) {
        this.notificationService = Objects.requireNonNull(notificationService, 
            "Notification service cannot be null");
        this.notificationMapper = Objects.requireNonNull(notificationMapper, 
            "Notification mapper cannot be null");
    }
    
    /**
     * Execute notification sending
     * 
     * @param request notification sending request
     * @return notification response
     */
    public Mono<NotificationResponse> execute(SendNotificationRequest request) {
        logger.info("Sending notification of type: {} to recipient: {}", 
            request.notificationType(), request.recipientEmail());
        
        return Mono.fromCallable(() -> {
                // Convert DTO to domain object
                Notification notification = notificationMapper.toDomain(request);
                
                // Generate correlation ID if not provided
                String correlationId = request.correlationId() != null ? 
                    request.correlationId() : generateCorrelationId();
                
                return new NotificationProcessingContext(notification, correlationId);
            })
            .flatMap(context -> sendNotification(context))
            .map(result -> notificationMapper.toResponse(result.notification(), result.deliveryResult()))
            .doOnSuccess(response -> logger.info("Notification sending completed for recipient: {} with status: {}", 
                request.recipientEmail(), response.status()))
            .doOnError(error -> logger.error("Notification sending failed for recipient: {}", 
                request.recipientEmail(), error));
    }
    
    /**
     * Send notification using domain service
     * 
     * @param context notification processing context
     * @return processing result
     */
    private Mono<NotificationProcessingResult> sendNotification(NotificationProcessingContext context) {
        return notificationService.sendNotification(context.notification(), context.correlationId())
            .map(deliveryResult -> {
                // Update notification status based on delivery results
                updateNotificationStatus(context.notification(), deliveryResult);
                
                return new NotificationProcessingResult(context.notification(), deliveryResult);
            })
            .onErrorResume(error -> {
                logger.error("Notification sending failed for notification: {} with correlation ID: {}", 
                    context.notification().getNotificationId(), context.correlationId(), error);
                
                // Return the notification in its current state (likely failed)
                return Mono.just(new NotificationProcessingResult(
                    context.notification(), 
                    new NotificationService.NotificationDeliveryResult(context.notification().getNotificationId())
                ));
            });
    }
    
    /**
     * Update notification status based on delivery results
     * 
     * @param notification notification to update
     * @param deliveryResult delivery results
     */
    private void updateNotificationStatus(Notification notification, 
                                        NotificationService.NotificationDeliveryResult deliveryResult) {
        if (deliveryResult.hasAnySuccess()) {
            // Status is managed internally by the notification aggregate
            logger.info("Notification sent successfully: {}", notification.getNotificationId());
        } else {
            // All channels failed
            logger.error("All delivery channels failed for notification: {}", notification.getNotificationId());
        }
    }
    
    /**
     * Generate correlation ID for tracing
     * 
     * @return unique correlation ID
     */
    private String generateCorrelationId() {
        return "NOTIF_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Notification Processing Context
     * 
     * Internal context object for notification processing
     */
    private record NotificationProcessingContext(
        Notification notification,
        String correlationId
    ) {}
    
    /**
     * Notification Processing Result
     * 
     * Internal result object for notification processing
     */
    private record NotificationProcessingResult(
        Notification notification,
        NotificationService.NotificationDeliveryResult deliveryResult
    ) {}
}