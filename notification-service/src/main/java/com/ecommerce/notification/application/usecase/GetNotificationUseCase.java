package com.ecommerce.notification.application.usecase;

import com.ecommerce.notification.application.dto.NotificationQueryResponse;
import com.ecommerce.notification.application.mapper.NotificationMapper;
import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Get Notification Use Case
 * 
 * Application service for retrieving notification information.
 * Handles notification queries and returns detailed notification data.
 * 
 * Application Layer:
 * - Orchestrates notification retrieval operations
 * - Handles data transformation
 * - Manages query operations
 */
@Service
public class GetNotificationUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(GetNotificationUseCase.class);
    
    private final NotificationMapper notificationMapper;
    private final com.ecommerce.notification.domain.repository.NotificationRepository notificationRepository;
    
    /**
     * Constructor with dependency injection
     */
    public GetNotificationUseCase(
            NotificationMapper notificationMapper,
            com.ecommerce.notification.domain.repository.NotificationRepository notificationRepository) {
        this.notificationMapper = Objects.requireNonNull(notificationMapper, 
            "Notification mapper cannot be null");
        this.notificationRepository = Objects.requireNonNull(notificationRepository,
            "Notification repository cannot be null");
    }
    
    /**
     * Execute notification retrieval by notification ID
     * 
     * @param notificationId notification identifier
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> execute(String notificationId) {
        logger.info("Retrieving notification information for notification ID: {}", notificationId);
        
        return Mono.fromCallable(() -> NotificationId.of(notificationId))
            .flatMap(this::findNotification)
            .map(notificationMapper::toQueryResponse)
            .doOnSuccess(response -> logger.info("Notification information retrieved for notification ID: {}", 
                notificationId))
            .doOnError(error -> logger.error("Failed to retrieve notification information for notification ID: {}", 
                notificationId, error));
    }
    
    /**
     * Execute notification retrieval by order ID
     * 
     * @param orderId order identifier
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> executeByOrderId(String orderId) {
        logger.info("Retrieving notification information for order ID: {}", orderId);
        
        return findNotificationByOrderId(orderId)
            .map(notificationMapper::toQueryResponse)
            .doOnSuccess(response -> logger.info("Notification information retrieved for order ID: {}", orderId))
            .doOnError(error -> logger.error("Failed to retrieve notification information for order ID: {}", 
                orderId, error));
    }
    
    /**
     * Execute notification retrieval by recipient email
     * 
     * @param recipientEmail recipient email
     * @return notification query response
     */
    public Mono<NotificationQueryResponse> executeByRecipientEmail(String recipientEmail) {
        logger.info("Retrieving notification information for recipient email: {}", recipientEmail);
        
        return findNotificationByRecipientEmail(recipientEmail)
            .map(notificationMapper::toQueryResponse)
            .doOnSuccess(response -> logger.info("Notification information retrieved for recipient email: {}", 
                recipientEmail))
            .doOnError(error -> logger.error("Failed to retrieve notification information for recipient email: {}", 
                recipientEmail, error));
    }
    
    /**
     * Find notification by notification ID
     * 
     * @param notificationId notification identifier
     * @return notification domain object
     */
    private Mono<Notification> findNotification(NotificationId notificationId) {
        return notificationRepository.findById(notificationId)
            .switchIfEmpty(Mono.error(new NotificationNotFoundException("Notification not found with ID: " + notificationId.value())));
    }
    
    /**
     * Find notification by order ID
     * 
     * @param orderId order identifier
     * @return notification domain object
     */
    private Mono<Notification> findNotificationByOrderId(String orderId) {
        return notificationRepository.findByOrderId(orderId)
            .switchIfEmpty(Mono.error(new NotificationNotFoundException("Notification not found for order ID: " + orderId)));
    }
    
    /**
     * Find notification by recipient email
     * 
     * @param recipientEmail recipient email
     * @return notification domain object
     */
    private Mono<Notification> findNotificationByRecipientEmail(String recipientEmail) {
        return notificationRepository.findByRecipientEmail(recipientEmail)
            .next()
            .switchIfEmpty(Mono.error(new NotificationNotFoundException("Notification not found for recipient email: " + recipientEmail)));
    }
    
    /**
     * Notification Not Found Exception
     */
    public static class NotificationNotFoundException extends RuntimeException {
        public NotificationNotFoundException(String message) {
            super(message);
        }
    }
}