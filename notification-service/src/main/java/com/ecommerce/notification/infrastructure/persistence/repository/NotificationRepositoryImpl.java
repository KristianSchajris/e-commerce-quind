package com.ecommerce.notification.infrastructure.persistence.repository;

import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.repository.NotificationRepository;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity;
import com.ecommerce.notification.infrastructure.persistence.mapper.NotificationEntityMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Notification Repository Implementation
 * 
 * Implementation of domain notification repository using MongoDB.
 * Bridges domain layer with infrastructure persistence layer.
 * 
 * Infrastructure Layer:
 * - Domain repository implementation
 * - Data access coordination
 * - Entity mapping coordination
 */
@Repository
public class NotificationRepositoryImpl implements NotificationRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationRepositoryImpl.class);
    
    private final MongoNotificationRepository mongoRepository;
    private final NotificationEntityMapper entityMapper;
    
    /**
     * Constructor with dependency injection
     */
    public NotificationRepositoryImpl(
            MongoNotificationRepository mongoRepository,
            NotificationEntityMapper entityMapper) {
        this.mongoRepository = Objects.requireNonNull(mongoRepository, 
            "Mongo notification repository cannot be null");
        this.entityMapper = Objects.requireNonNull(entityMapper, 
            "Notification entity mapper cannot be null");
    }
    
    @Override
    public Mono<Notification> save(Notification notification) {
        logger.debug("Saving notification: {}", notification.getNotificationId());
        
        return Mono.fromCallable(() -> entityMapper.toEntity(notification))
            .flatMap(mongoRepository::save)
            .map(entityMapper::toDomain)
            .doOnSuccess(saved -> logger.debug("Notification saved successfully: {}", saved.getNotificationId()))
            .doOnError(error -> logger.error("Failed to save notification: {}", 
                notification.getNotificationId(), error));
    }
    
    @Override
    public Mono<Notification> findById(NotificationId notificationId) {
        logger.debug("Finding notification by ID: {}", notificationId);
        
        return mongoRepository.findByNotificationId(notificationId.value())
            .map(entityMapper::toDomain)
            .doOnSuccess(found -> {
                if (found != null) {
                    logger.debug("Notification found: {}", notificationId);
                } else {
                    logger.debug("Notification not found: {}", notificationId);
                }
            })
            .doOnError(error -> logger.error("Failed to find notification by ID: {}", notificationId, error));
    }
    
    @Override
    public Mono<Notification> findByOrderId(String orderId) {
        logger.debug("Finding notification by order ID: {}", orderId);
        
        return mongoRepository.findByOrderId(orderId)
            .map(entityMapper::toDomain)
            .doOnSuccess(found -> {
                if (found != null) {
                    logger.debug("Notification found for order: {}", orderId);
                } else {
                    logger.debug("Notification not found for order: {}", orderId);
                }
            })
            .doOnError(error -> logger.error("Failed to find notification by order ID: {}", orderId, error));
    }
    
    @Override
    public Flux<Notification> findByRecipientEmail(String recipientEmail) {
        logger.debug("Finding notifications by recipient email: {}", recipientEmail);
        
        return mongoRepository.findByRecipientEmailOrderByCreatedAtDesc(recipientEmail)
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed finding notifications for recipient: {}", recipientEmail))
            .doOnError(error -> logger.error("Failed to find notifications by recipient email: {}", 
                recipientEmail, error));
    }
    
    @Override
    public Flux<Notification> findByRecipientUserId(Long recipientUserId) {
        logger.debug("Finding notifications by recipient user ID: {}", recipientUserId);
        
        return mongoRepository.findByRecipientUserIdOrderByCreatedAtDesc(recipientUserId)
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed finding notifications for user: {}", recipientUserId))
            .doOnError(error -> logger.error("Failed to find notifications by recipient user ID: {}", 
                recipientUserId, error));
    }
    
    @Override
    public Flux<Notification> findByStatus(String status) {
        logger.debug("Finding notifications by status: {}", status);
        
        return mongoRepository.findByStatusOrderByCreatedAtDesc(status)
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed finding notifications with status: {}", status))
            .doOnError(error -> logger.error("Failed to find notifications by status: {}", status, error));
    }
    
    @Override
    public Flux<Notification> findFailedNotificationsForRetry() {
        logger.debug("Finding failed notifications for retry");
        
        return mongoRepository.findFailedNotificationsForRetry()
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed finding failed notifications for retry"))
            .doOnError(error -> logger.error("Failed to find failed notifications for retry", error));
    }
    
    @Override
    public Mono<Notification> update(Notification notification) {
        logger.debug("Updating notification: {}", notification.getNotificationId());
        
        return mongoRepository.findByNotificationId(notification.getNotificationId().value())
            .switchIfEmpty(Mono.error(new RuntimeException("Notification not found for update: " + 
                notification.getNotificationId())))
            .flatMap(existingEntity -> {
                // Update the existing entity with new data
                NotificationEntity updatedEntity = entityMapper.toEntity(notification);
                updatedEntity.setId(existingEntity.getId()); // Preserve MongoDB ID
                return mongoRepository.save(updatedEntity);
            })
            .map(entityMapper::toDomain)
            .doOnSuccess(updated -> logger.debug("Notification updated successfully: {}", 
                updated.getNotificationId()))
            .doOnError(error -> logger.error("Failed to update notification: {}", 
                notification.getNotificationId(), error));
    }
    
    @Override
    public Mono<Void> deleteById(NotificationId notificationId) {
        logger.debug("Deleting notification by ID: {}", notificationId);
        
        return mongoRepository.deleteByNotificationId(notificationId.value())
            .doOnSuccess(result -> logger.debug("Notification deleted successfully: {}", notificationId))
            .doOnError(error -> logger.error("Failed to delete notification: {}", notificationId, error));
    }
    
    @Override
    public Mono<Boolean> existsById(NotificationId notificationId) {
        logger.debug("Checking if notification exists: {}", notificationId);
        
        return mongoRepository.existsByNotificationId(notificationId.value())
            .doOnSuccess(exists -> logger.debug("Notification exists check for {}: {}", notificationId, exists))
            .doOnError(error -> logger.error("Failed to check if notification exists: {}", 
                notificationId, error));
    }
    
    @Override
    public Flux<Notification> findByRecipientUserIdWithPagination(Long recipientUserId, int limit, int offset) {
        logger.debug("Finding notifications by recipient user ID with pagination: userId={}, limit={}, offset={}", 
                   recipientUserId, limit, offset);
        
        return mongoRepository.findByRecipientUserIdWithPagination(recipientUserId, limit, offset)
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed paginated search for user: {}", recipientUserId))
            .doOnError(error -> logger.error("Failed to find notifications with pagination for user: {}", 
                recipientUserId, error));
    }
    
    @Override
    public Flux<Notification> findByIdGreaterThan(NotificationId lastNotificationId, int limit) {
        logger.debug("Finding notifications with ID greater than: {}, limit: {}", lastNotificationId, limit);
        
        return mongoRepository.findByNotificationIdGreaterThanOrderByNotificationIdAsc(lastNotificationId.value(), limit)
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed cursor-based pagination from ID: {}", lastNotificationId))
            .doOnError(error -> logger.error("Failed to find notifications by ID greater than: {}", 
                lastNotificationId, error));
    }
    
    @Override
    public Flux<Notification> findByRecipientUserIdOrderedById(Long recipientUserId, NotificationId lastNotificationId, int limit) {
        logger.debug("Finding notifications by user ID ordered by ID: userId={}, lastId={}, limit={}", 
                   recipientUserId, lastNotificationId, limit);
        
        if (lastNotificationId == null) {
            return mongoRepository.findByRecipientUserIdOrderByNotificationIdAsc(recipientUserId, limit)
                .map(entityMapper::toDomain);
        } else {
            return mongoRepository.findByRecipientUserIdAndNotificationIdGreaterThanOrderByNotificationIdAsc(
                    recipientUserId, lastNotificationId.value(), limit)
                .map(entityMapper::toDomain);
        }
    }
    
    @Override
    public Mono<Long> countByRecipientUserId(Long recipientUserId) {
        logger.debug("Counting notifications for recipient user ID: {}", recipientUserId);
        
        return mongoRepository.countByRecipientUserId(recipientUserId)
            .doOnSuccess(count -> logger.debug("Found {} notifications for user: {}", count, recipientUserId))
            .doOnError(error -> logger.error("Failed to count notifications for user: {}", recipientUserId, error));
    }
    
    @Override
    public Mono<Notification> findByCorrelationId(String correlationId) {
        logger.debug("Finding notification by correlation ID: {}", correlationId);
        
        return mongoRepository.findByCorrelationId(correlationId)
            .map(entityMapper::toDomain)
            .doOnSuccess(found -> {
                if (found != null) {
                    logger.debug(
                        "Notification found for correlation ID: {}",
                        correlationId
                    );
                } else {
                    logger.debug(
                        "Notification not found for correlation ID: {}",
                        correlationId
                    );
                }
            })
            .doOnError(
                error -> logger.error(
                    "Failed to find notification by correlation ID: {}", 
                    correlationId,
                    error
                )
            );
    }
    
    @Override
    public Flux<Notification> findByIdRange(NotificationId startId, NotificationId endId) {
        logger.debug("Finding notifications by ID range: {} to {}", startId, endId);
        
        return mongoRepository.findByNotificationIdBetweenOrderByNotificationIdAsc(startId.value(), endId.value())
            .map(entityMapper::toDomain)
            .doOnComplete(() -> logger.debug("Completed range search from {} to {}", startId, endId))
            .doOnError(
                error -> logger.error("Failed to find notifications by ID range: {} to {}", 
                startId, endId, error)
            );
    }
}