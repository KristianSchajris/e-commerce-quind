package com.ecommerce.notification.domain.repository;

import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Notification Repository Interface
 * 
 * Domain repository interface for notification persistence operations.
 * Defines the contract for notification data access without implementation details.
 * 
 * Domain Layer:
 * - Defines repository contract
 * - Domain-focused operations
 * - Technology-agnostic interface
 */
public interface NotificationRepository {
    
    /**
     * Save notification
     * 
     * @param notification notification to save
     * @return saved notification
     */
    Mono<Notification> save(Notification notification);
    
    /**
     * Find notification by ID
     * 
     * @param notificationId notification identifier
     * @return notification if found
     */
    Mono<Notification> findById(NotificationId notificationId);
    
    /**
     * Find notification by order ID
     * 
     * @param orderId order identifier
     * @return notification if found
     */
    Mono<Notification> findByOrderId(String orderId);
    
    /**
     * Find notifications by recipient email
     * 
     * @param recipientEmail recipient email
     * @return notifications for recipient
     */
    Flux<Notification> findByRecipientEmail(String recipientEmail);
    
    /**
     * Find notifications by recipient user ID
     * 
     * @param recipientUserId recipient user ID (Long)
     * @return notifications for recipient
     */
    Flux<Notification> findByRecipientUserId(Long recipientUserId);
    
    /**
     * Find notifications by status
     * 
     * @param status delivery status
     * @return notifications with status
     */
    Flux<Notification> findByStatus(String status);
    
    /**
     * Find failed notifications for retry
     * 
     * @return failed notifications eligible for retry
     */
    Flux<Notification> findFailedNotificationsForRetry();
    
    /**
     * Update notification
     * 
     * @param notification notification to update
     * @return updated notification
     */
    Mono<Notification> update(Notification notification);
    
    /**
     * Delete notification
     * 
     * @param notificationId notification identifier
     * @return completion signal
     */
    Mono<Void> deleteById(NotificationId notificationId);
    
    /**
     * Check if notification exists
     * 
     * @param notificationId notification identifier
     * @return true if exists
     */
    Mono<Boolean> existsById(NotificationId notificationId);
    
    /**
     * Find notifications by recipient user ID with pagination
     * 
     * @param recipientUserId recipient user ID (Long)
     * @param limit maximum number of results
     * @param offset number of results to skip
     * @return paginated notifications for recipient
     */
    Flux<Notification> findByRecipientUserIdWithPagination(Long recipientUserId, int limit, int offset);
    
    /**
     * Find notifications with ID greater than specified value (for cursor-based pagination)
     * 
     * @param lastNotificationId last notification ID from previous page
     * @param limit maximum number of results
     * @return notifications with ID greater than specified
     */
    Flux<Notification> findByIdGreaterThan(NotificationId lastNotificationId, int limit);
    
    /**
     * Find notifications by recipient user ID with ID ordering for pagination
     * 
     * @param recipientUserId recipient user ID (Long)
     * @param lastNotificationId last notification ID from previous page (null for first page)
     * @param limit maximum number of results
     * @return ordered notifications for recipient
     */
    Flux<Notification> findByRecipientUserIdOrderedById(Long recipientUserId, NotificationId lastNotificationId, int limit);
    
    /**
     * Count notifications by recipient user ID
     * 
     * @param recipientUserId recipient user ID (Long)
     * @return count of notifications for recipient
     */
    Mono<Long> countByRecipientUserId(Long recipientUserId);
    
    /**
     * Find notification by external correlation ID (for migration support)
     * 
     * @param correlationId external correlation ID
     * @return notification if found
     */
    Mono<Notification> findByCorrelationId(String correlationId);
    
    /**
     * Find notifications by ID range (for batch processing)
     * 
     * @param startId start notification ID (inclusive)
     * @param endId end notification ID (exclusive)
     * @return notifications in ID range
     */
    Flux<Notification> findByIdRange(NotificationId startId, NotificationId endId);
}