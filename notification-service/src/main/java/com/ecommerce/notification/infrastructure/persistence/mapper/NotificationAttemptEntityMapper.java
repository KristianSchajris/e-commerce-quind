package com.ecommerce.notification.infrastructure.persistence.mapper;

import com.ecommerce.notification.domain.entity.NotificationAttempt;
import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.infrastructure.persistence.entity.NotificationAttemptEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Notification Attempt Entity Mapper
 * 
 * Specialized mapper for notification attempt entities with integer ID support.
 * Handles bidirectional conversion between domain attempts and persistence entities.
 * 
 * Infrastructure Layer:
 * - Attempt-specific mapping logic
 * - Integer ID conversion and validation
 * - Time zone handling for attempt timestamps
 * - Error handling for attempt data
 */
@Component
public class NotificationAttemptEntityMapper {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationAttemptEntityMapper.class);
    
    /**
     * Convert domain notification attempt to persistence entity
     * 
     * @param attempt domain notification attempt
     * @return notification attempt entity
     * @throws IllegalArgumentException if attempt contains invalid data
     */
    public NotificationAttemptEntity toEntity(NotificationAttempt attempt) {
        if (attempt == null) {
            logger.debug("Received null attempt for entity conversion");
            return null;
        }
        
        try {
            logger.debug("Converting domain attempt to entity: {}", attempt.getAttemptId());
            
            // Validate attempt data
            validateAttemptData(attempt);
            
            // Convert timestamps with proper timezone handling
            LocalDateTime attemptedAt = convertInstantToLocalDateTime(attempt.getAttemptedAt());
            LocalDateTime sentAt = convertInstantToLocalDateTime(attempt.getSentAt());
            LocalDateTime deliveredAt = convertInstantToLocalDateTime(attempt.getDeliveredAt());
            
            // Calculate processing time safely
            int processingTimeMs = calculateProcessingTime(attempt);
            
            NotificationAttemptEntity entity = new NotificationAttemptEntity(
                attempt.getAttemptId(),
                attempt.getAttemptNumber(),
                attempt.getDeliveryChannel(),
                attempt.getDeliveryProvider(),
                attempt.getStatus(),
                attempt.getExternalMessageId(),
                attempt.getErrorCode(),
                attempt.getErrorMessage(),
                attemptedAt,
                deliveredAt,
                processingTimeMs,
                null // correlationId - not available in current domain model
            );
            
            logger.debug("Successfully converted attempt to entity: {}", attempt.getAttemptId());
            return entity;
            
        } catch (Exception e) {
            logger.error("Failed to convert attempt to entity: {}", attempt.getAttemptId(), e);
            throw new IllegalArgumentException("Failed to convert attempt to entity", e);
        }
    }
    
    /**
     * Convert persistence attempt entity to domain attempt
     * 
     * @param entity attempt entity
     * @param notificationId parent notification ID
     * @return domain notification attempt
     * @throws IllegalArgumentException if entity contains invalid data
     */
    public NotificationAttempt toDomain(NotificationAttemptEntity entity, NotificationId notificationId) {
        if (entity == null) {
            logger.debug("Received null entity for domain conversion");
            return null;
        }
        
        try {
            logger.debug("Converting entity to domain attempt: {}", entity.getAttemptId());
            
            // Validate entity data
            validateEntityData(entity);
            
            // Create base attempt
            NotificationAttempt attempt = NotificationAttempt.create(
                entity.getAttemptId(),
                notificationId,
                entity.getChannel(),
                entity.getProvider(),
                entity.getAttemptNumber()
            );
            
            // Apply status and timing information
            applyStatusAndTiming(attempt, entity);
            
            logger.debug("Successfully converted entity to domain attempt: {}", entity.getAttemptId());
            return attempt;
            
        } catch (Exception e) {
            logger.error("Failed to convert entity to domain attempt: {}", entity.getAttemptId(), e);
            throw new IllegalArgumentException("Failed to convert entity to domain attempt", e);
        }
    }
    
    /**
     * Convert list of domain attempts to entities
     * 
     * @param attempts list of domain attempts
     * @return list of attempt entities
     */
    public List<NotificationAttemptEntity> toEntityList(List<NotificationAttempt> attempts) {
        if (attempts == null) {
            logger.debug("Received null attempts list for entity conversion");
            return new ArrayList<>();
        }
        
        logger.debug("Converting {} attempts to entities", attempts.size());
        
        List<NotificationAttemptEntity> entities = attempts.stream()
            .filter(Objects::nonNull)
            .map(this::toEntity)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        logger.debug("Successfully converted {} attempts to entities", entities.size());
        return entities;
    }
    
    /**
     * Convert list of entities to domain attempts
     * 
     * @param entities list of attempt entities
     * @param notificationId parent notification ID
     * @return list of domain attempts
     */
    public List<NotificationAttempt> toDomainList(List<NotificationAttemptEntity> entities, NotificationId notificationId) {
        if (entities == null) {
            logger.debug("Received null entities list for domain conversion");
            return new ArrayList<>();
        }
        
        logger.debug("Converting {} entities to domain attempts", entities.size());
        
        List<NotificationAttempt> attempts = entities.stream()
            .filter(Objects::nonNull)
            .map(entity -> toDomain(entity, notificationId))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        logger.debug("Successfully converted {} entities to domain attempts", attempts.size());
        return attempts;
    }
    
    /**
     * Update entity with domain attempt changes
     * 
     * @param entity existing entity to update
     * @param attempt domain attempt with updates
     * @return updated entity
     */
    public NotificationAttemptEntity updateEntity(NotificationAttemptEntity entity, NotificationAttempt attempt) {
        if (entity == null || attempt == null) {
            throw new IllegalArgumentException("Entity and attempt cannot be null for update");
        }
        
        try {
            logger.debug("Updating entity with attempt changes: {}", attempt.getAttemptId());
            
            // Validate IDs match
            if (!Objects.equals(entity.getAttemptId(), attempt.getAttemptId())) {
                throw new IllegalArgumentException("Attempt ID mismatch during update");
            }
            
            // Update mutable fields
            entity.setStatus(attempt.getStatus());
            entity.setExternalMessageId(attempt.getExternalMessageId());
            entity.setErrorCode(attempt.getErrorCode());
            entity.setErrorMessage(attempt.getErrorMessage());
            entity.setDeliveredAt(convertInstantToLocalDateTime(attempt.getDeliveredAt()));
            entity.setProcessingTimeMs(calculateProcessingTime(attempt));
            
            logger.debug("Successfully updated entity: {}", attempt.getAttemptId());
            return entity;
            
        } catch (Exception e) {
            logger.error("Failed to update entity with attempt changes: {}", attempt.getAttemptId(), e);
            throw new IllegalArgumentException("Failed to update entity with attempt changes", e);
        }
    }
    
    // Validation methods
    
    /**
     * Validate domain attempt data
     */
    private void validateAttemptData(NotificationAttempt attempt) {
        if (attempt.getAttemptId() == null || attempt.getAttemptId() <= 0) {
            throw new IllegalArgumentException("Invalid attempt ID: " + attempt.getAttemptId());
        }
        
        if (attempt.getNotificationId() == null || attempt.getNotificationId().value() <= 0) {
            throw new IllegalArgumentException("Invalid notification ID: " + attempt.getNotificationId());
        }
        
        if (attempt.getDeliveryChannel() == null || attempt.getDeliveryChannel().trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery channel cannot be null or empty");
        }
        
        if (attempt.getDeliveryProvider() == null || attempt.getDeliveryProvider().trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery provider cannot be null or empty");
        }
        
        if (attempt.getAttemptNumber() <= 0) {
            throw new IllegalArgumentException("Attempt number must be positive: " + attempt.getAttemptNumber());
        }
        
        if (attempt.getStatus() == null) {
            throw new IllegalArgumentException("Attempt status cannot be null");
        }
    }
    
    /**
     * Validate entity data
     */
    private void validateEntityData(NotificationAttemptEntity entity) {
        if (entity.getAttemptId() == null || entity.getAttemptId() <= 0) {
            throw new IllegalArgumentException("Invalid attempt ID in entity: " + entity.getAttemptId());
        }
        
        if (entity.getChannel() == null || entity.getChannel().trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery channel cannot be null or empty in entity");
        }
        
        if (entity.getProvider() == null || entity.getProvider().trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery provider cannot be null or empty in entity");
        }
        
        if (entity.getAttemptNumber() <= 0) {
            throw new IllegalArgumentException("Attempt number must be positive in entity: " + entity.getAttemptNumber());
        }
        
        if (entity.getStatus() == null) {
            throw new IllegalArgumentException("Attempt status cannot be null in entity");
        }
    }
    
    // Utility methods
    
    /**
     * Convert Instant to LocalDateTime with null safety
     */
    private LocalDateTime convertInstantToLocalDateTime(Instant instant) {
        return instant != null ? LocalDateTime.ofInstant(instant, ZoneOffset.UTC) : null;
    }
    
    /**
     * Convert LocalDateTime to Instant with null safety
     */
    private Instant convertLocalDateTimeToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.toInstant(ZoneOffset.UTC) : null;
    }
    
    /**
     * Calculate processing time safely
     */
    private int calculateProcessingTime(NotificationAttempt attempt) {
        Long durationMs = attempt.getDeliveryDurationMs();
        if (durationMs != null && durationMs >= 0 && durationMs <= Integer.MAX_VALUE) {
            return durationMs.intValue();
        }
        return 0;
    }
    
    /**
     * Apply status and timing information from entity to domain attempt
     * Note: This is a simplified implementation. In a real scenario, you might need
     * additional methods in the domain model to set these values.
     */
    private void applyStatusAndTiming(NotificationAttempt attempt, NotificationAttemptEntity entity) {
        // This would require additional methods in the domain model to set status and timing
        // For now, we'll just log the information that would be applied
        logger.debug("Would apply status {} and timing information to attempt {}", 
                   entity.getStatus(), entity.getAttemptId());
        
        // In a complete implementation, you might have methods like:
        // if (entity.getStatus() == DeliveryStatus.SENT && entity.getExternalMessageId() != null) {
        //     attempt.markAsSent(entity.getExternalMessageId());
        // }
        // if (entity.getStatus() == DeliveryStatus.DELIVERED) {
        //     attempt.markAsDelivered();
        // }
        // if (entity.getStatus() == DeliveryStatus.FAILED) {
        //     attempt.markAsFailed(entity.getErrorCode(), entity.getErrorMessage());
        // }
    }
    
    /**
     * Create a minimal attempt entity for testing or placeholder purposes
     * 
     * @param attemptId attempt ID
     * @param notificationId notification ID
     * @param channel delivery channel
     * @param provider delivery provider
     * @return minimal attempt entity
     */
    public NotificationAttemptEntity createMinimalEntity(Long attemptId, Long notificationId, 
                                                       String channel, String provider) {
        return new NotificationAttemptEntity(
            attemptId,
            1, // attempt number
            channel,
            provider,
            DeliveryStatus.PENDING,
            null, // external message ID
            null, // error code
            null, // error message
            LocalDateTime.now(),
            null, // delivered at
            0, // processing time
            null // correlation ID
        );
    }
}