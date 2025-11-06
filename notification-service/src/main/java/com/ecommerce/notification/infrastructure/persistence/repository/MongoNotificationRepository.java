package com.ecommerce.notification.infrastructure.persistence.repository;

import com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * MongoDB Notification Repository
 * 
 * Spring Data MongoDB repository for notification persistence.
 * Provides reactive database operations for notification entities.
 * 
 * Infrastructure Layer:
 * - Database access implementation
 * - MongoDB-specific operations
 * - Reactive data access
 */
@Repository
public interface MongoNotificationRepository extends ReactiveMongoRepository<NotificationEntity, Long> {
    
    /**
     * Find notification by notification ID
     * 
     * @param notificationId notification identifier (Long)
     * @return notification entity if found
     */
    Mono<NotificationEntity> findByNotificationId(Long notificationId);
    
    /**
     * Find notification by order ID
     * 
     * @param orderId order identifier
     * @return notification entity if found
     */
    Mono<NotificationEntity> findByOrderId(String orderId);
    
    /**
     * Find notifications by recipient email
     * 
     * @param recipientEmail recipient email
     * @return notification entities for recipient
     */
    Flux<NotificationEntity> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);
    
    /**
     * Find notifications by recipient user ID
     * 
     * @param recipientUserId recipient user ID (Long)
     * @return notification entities for recipient
     */
    Flux<NotificationEntity> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);
    
    /**
     * Find notifications by status
     * 
     * @param status delivery status
     * @return notification entities with status
     */
    Flux<NotificationEntity> findByStatusOrderByCreatedAtDesc(String status);
    
    /**
     * Find failed notifications for retry
     * 
     * @return failed notification entities eligible for retry
     */
    @Query("{ 'status': 'FAILED', 'attempt_count': { $lt: 3 } }")
    Flux<NotificationEntity> findFailedNotificationsForRetry();
    
    /**
     * Find notification by correlation ID
     * 
     * @param correlationId correlation identifier
     * @return notification entity with correlation ID
     */
    Mono<NotificationEntity> findByCorrelationId(String correlationId);
    
    /**
     * Check if notification exists by notification ID
     * 
     * @param notificationId notification identifier (Long)
     * @return true if exists
     */
    Mono<Boolean> existsByNotificationId(Long notificationId);
    
    /**
     * Delete notification by notification ID
     * 
     * @param notificationId notification identifier (Long)
     * @return deletion result
     */
    Mono<Void> deleteByNotificationId(Long notificationId);
    
    /**
     * Count notifications by recipient email
     * 
     * @param recipientEmail recipient email
     * @return count of notifications
     */
    Mono<Long> countByRecipientEmail(String recipientEmail);
    
    /**
     * Count notifications by status
     * 
     * @param status delivery status
     * @return count of notifications
     */
    Mono<Long> countByStatus(String status);
    
    /**
     * Count notifications by recipient user ID
     * 
     * @param recipientUserId recipient user ID (Long)
     * @return count of notifications
     */
    Mono<Long> countByRecipientUserId(Long recipientUserId);
    
    /**
     * Find notifications by recipient user ID with pagination
     * 
     * @param recipientUserId recipient user ID (Long)
     * @param limit maximum number of results
     * @param offset number of results to skip
     * @return paginated notification entities
     */
    @Query(value = "{ 'recipient_user_id': ?0 }", sort = "{ 'created_at': -1 }")
    Flux<NotificationEntity> findByRecipientUserIdWithPagination(Long recipientUserId, int limit, int offset);
    
    /**
     * Find notifications with notification ID greater than specified value
     * 
     * @param notificationId minimum notification ID (exclusive)
     * @param limit maximum number of results
     * @return notification entities with ID greater than specified
     */
    @Query(value = "{ 'notification_id': { $gt: ?0 } }", sort = "{ 'notification_id': 1 }")
    Flux<NotificationEntity> findByNotificationIdGreaterThanOrderByNotificationIdAsc(Long notificationId, int limit);
    
    /**
     * Find notifications by recipient user ID ordered by notification ID
     * 
     * @param recipientUserId recipient user ID (Long)
     * @param limit maximum number of results
     * @return notification entities ordered by ID
     */
    @Query(value = "{ 'recipient_user_id': ?0 }", sort = "{ 'notification_id': 1 }")
    Flux<NotificationEntity> findByRecipientUserIdOrderByNotificationIdAsc(Long recipientUserId, int limit);
    
    /**
     * Find notifications by recipient user ID and notification ID greater than specified
     * 
     * @param recipientUserId recipient user ID (Long)
     * @param notificationId minimum notification ID (exclusive)
     * @param limit maximum number of results
     * @return notification entities matching criteria
     */
    @Query(value = "{ 'recipient_user_id': ?0, 'notification_id': { $gt: ?1 } }", sort = "{ 'notification_id': 1 }")
    Flux<NotificationEntity> findByRecipientUserIdAndNotificationIdGreaterThanOrderByNotificationIdAsc(
            Long recipientUserId, Long notificationId, int limit);
    
    /**
     * Find notifications by notification ID range
     * 
     * @param startId start notification ID (inclusive)
     * @param endId end notification ID (exclusive)
     * @return notification entities in range
     */
    @Query(value = "{ 'notification_id': { $gte: ?0, $lt: ?1 } }", sort = "{ 'notification_id': 1 }")
    Flux<NotificationEntity> findByNotificationIdBetweenOrderByNotificationIdAsc(Long startId, Long endId);
}