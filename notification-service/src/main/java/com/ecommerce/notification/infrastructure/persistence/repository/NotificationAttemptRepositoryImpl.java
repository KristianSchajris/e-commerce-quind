package com.ecommerce.notification.infrastructure.persistence.repository;

import com.ecommerce.notification.domain.entity.NotificationAttempt;
import com.ecommerce.notification.domain.repository.NotificationAttemptRepository;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.infrastructure.persistence.entity.NotificationAttemptEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Notification Attempt Repository Implementation
 * 
 * Implementation of domain attempt repository using MongoDB aggregation.
 * Provides specialized queries for embedded attempt documents.
 * 
 * Infrastructure Layer:
 * - Domain repository implementation
 * - MongoDB aggregation operations
 * - Attempt-specific data access
 */
@Repository
public class NotificationAttemptRepositoryImpl implements NotificationAttemptRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationAttemptRepositoryImpl.class);
    
    @Autowired
    private ReactiveMongoTemplate mongoTemplate;
    
    @Override
    public Mono<NotificationAttempt> findById(Long attemptId) {
        logger.debug("Finding attempt by ID: {}", attemptId);
        
        Query query = new Query(Criteria.where("attempts.attempt_id").is(attemptId));
        
        return mongoTemplate.findOne(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> {
                return Flux.fromIterable(entity.getAttempts())
                    .filter(attempt -> Objects.equals(attempt.getAttemptId(), attemptId))
                    .next()
                    .map(this::toDomainAttempt);
            })
            .doOnSuccess(found -> {
                if (found != null) {
                    logger.debug("Attempt found: {}", attemptId);
                } else {
                    logger.debug("Attempt not found: {}", attemptId);
                }
            })
            .doOnError(error -> logger.error("Failed to find attempt by ID: {}", attemptId, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByNotificationId(NotificationId notificationId) {
        logger.debug("Finding attempts by notification ID: {}", notificationId);
        
        Query query = new Query(Criteria.where("notification_id").is(notificationId.value()));
        
        return mongoTemplate.findOne(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMapMany(entity -> Flux.fromIterable(entity.getAttempts()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts for notification: {}", notificationId))
            .doOnError(error -> logger.error("Failed to find attempts by notification ID: {}", notificationId, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByDeliveryChannel(String deliveryChannel) {
        logger.debug("Finding attempts by delivery channel: {}", deliveryChannel);
        
        Query query = new Query(Criteria.where("attempts.channel").is(deliveryChannel));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> deliveryChannel.equals(attempt.getChannel()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts for channel: {}", deliveryChannel))
            .doOnError(error -> logger.error("Failed to find attempts by delivery channel: {}", deliveryChannel, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByDeliveryProvider(String deliveryProvider) {
        logger.debug("Finding attempts by delivery provider: {}", deliveryProvider);
        
        Query query = new Query(Criteria.where("attempts.provider").is(deliveryProvider));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> deliveryProvider.equals(attempt.getProvider()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts for provider: {}", deliveryProvider))
            .doOnError(error -> logger.error("Failed to find attempts by delivery provider: {}", deliveryProvider, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByStatus(String status) {
        logger.debug("Finding attempts by status: {}", status);
        
        Query query = new Query(Criteria.where("attempts.status").is(status));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> status.equals(attempt.getStatus().toString()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts with status: {}", status))
            .doOnError(error -> logger.error("Failed to find attempts by status: {}", status, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByErrorCode(String errorCode) {
        logger.debug("Finding attempts by error code: {}", errorCode);
        
        Query query = new Query(Criteria.where("attempts.error_code").is(errorCode));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> errorCode.equals(attempt.getErrorCode()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts with error code: {}", errorCode))
            .doOnError(error -> logger.error("Failed to find attempts by error code: {}", errorCode, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByIdRange(Long startId, Long endId) {
        logger.debug("Finding attempts by ID range: {} to {}", startId, endId);
        
        Query query = new Query(Criteria.where("attempts.attempt_id").gte(startId).lt(endId));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> attempt.getAttemptId() != null && 
                             attempt.getAttemptId() >= startId && 
                             attempt.getAttemptId() < endId)
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts in range: {} to {}", startId, endId))
            .doOnError(error -> logger.error("Failed to find attempts by ID range: {} to {}", startId, endId, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByDeliveryChannelAndStatus(String deliveryChannel, String status) {
        logger.debug("Finding attempts by channel and status: {} - {}", deliveryChannel, status);
        
        Query query = new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("channel").is(deliveryChannel).and("status").is(status)));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> deliveryChannel.equals(attempt.getChannel()) && 
                             status.equals(attempt.getStatus().toString()))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts for channel {} with status {}", 
                         deliveryChannel, status))
            .doOnError(error -> logger.error("Failed to find attempts by channel and status: {} - {}", 
                       deliveryChannel, status, error));
    }
    
    @Override
    public Flux<NotificationAttempt> findByProviderAndTimeRange(String deliveryProvider, String startTime, String endTime) {
        logger.debug("Finding attempts by provider and time range: {} from {} to {}", 
                   deliveryProvider, startTime, endTime);
        
        LocalDateTime start = LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime end = LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        Query query = new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("provider").is(deliveryProvider)
                .and("attempted_at").gte(start).lte(end)));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> deliveryProvider.equals(attempt.getProvider()) &&
                             attempt.getAttemptedAt() != null &&
                             start != null && end != null &&
                             !attempt.getAttemptedAt().isBefore(start) &&
                             !attempt.getAttemptedAt().isAfter(end))
            .map(this::toDomainAttempt)
            .doOnComplete(() -> logger.debug("Completed finding attempts for provider {} in time range", deliveryProvider))
            .doOnError(error -> logger.error("Failed to find attempts by provider and time range: {}", 
                       deliveryProvider, error));
    }
    
    @Override
    public Mono<Long> countByDeliveryChannel(String deliveryChannel) {
        logger.debug("Counting attempts by delivery channel: {}", deliveryChannel);
        
        Query query = new Query(Criteria.where("attempts.channel").is(deliveryChannel));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> deliveryChannel.equals(attempt.getChannel()))
            .count()
            .doOnSuccess(count -> logger.debug("Found {} attempts for channel: {}", count, deliveryChannel))
            .doOnError(error -> logger.error("Failed to count attempts by delivery channel: {}", deliveryChannel, error));
    }
    
    @Override
    public Mono<Long> countByStatus(String status) {
        logger.debug("Counting attempts by status: {}", status);
        
        Query query = new Query(Criteria.where("attempts.status").is(status));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> status.equals(attempt.getStatus().toString()))
            .count()
            .doOnSuccess(count -> logger.debug("Found {} attempts with status: {}", count, status))
            .doOnError(error -> logger.error("Failed to count attempts by status: {}", status, error));
    }
    
    @Override
    public Mono<Long> countByErrorCode(String errorCode) {
        logger.debug("Counting attempts by error code: {}", errorCode);
        
        Query query = new Query(Criteria.where("attempts.error_code").is(errorCode));
        
        return mongoTemplate.find(query, com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity.class)
            .flatMap(entity -> Flux.fromIterable(entity.getAttempts()))
            .filter(attempt -> errorCode.equals(attempt.getErrorCode()))
            .count()
            .doOnSuccess(count -> logger.debug("Found {} attempts with error code: {}", count, errorCode))
            .doOnError(error -> logger.error("Failed to count attempts by error code: {}", errorCode, error));
    }
    
    /**
     * Convert NotificationAttemptEntity to domain NotificationAttempt
     * 
     * @param entity attempt entity
     * @return domain attempt
     */
    private NotificationAttempt toDomainAttempt(NotificationAttemptEntity entity) {
        // Note: This is a simplified conversion. In a real implementation,
        // you would need to reconstruct the full domain object with proper validation
        // and potentially fetch the associated NotificationId
        
        // For now, we'll create a basic attempt with the available data
        // This would need to be enhanced based on the actual domain model requirements
        
        return NotificationAttempt.create(
            entity.getAttemptId(),
            // Note: NotificationId would need to be resolved from the parent notification
            com.ecommerce.notification.domain.valueobject.NotificationId.of(1L), // Placeholder
            entity.getChannel(),
            entity.getProvider(),
            entity.getAttemptNumber()
        );
    }
}