package com.ecommerce.notification.infrastructure.persistence.mapper;

import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.entity.NotificationAttempt;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import com.ecommerce.notification.domain.valueobject.RecipientInfo;
import com.ecommerce.notification.infrastructure.persistence.entity.NotificationAttemptEntity;
import com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Notification Entity Mapper
 * 
 * Maps between domain notification objects and persistence entities.
 * Handles conversion logic between domain and infrastructure layers with integer ID support.
 * Provides robust error handling and validation for ID conversions.
 * 
 * Infrastructure Layer:
 * - Entity mapping logic
 * - Domain to persistence conversion
 * - Integer ID conversion and validation
 * - Data transformation with error handling
 */
@Component
public class NotificationEntityMapper {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationEntityMapper.class);
    
    /**
     * Convert domain notification to persistence entity
     * 
     * @param notification domain notification
     * @return notification entity
     * @throws IllegalArgumentException if notification contains invalid data
     */
    public NotificationEntity toEntity(Notification notification) {
        if (notification == null) {
            logger.debug("Received null notification for entity conversion");
            return null;
        }
        
        try {
            logger.debug("Converting domain notification to entity: {}", notification.getNotificationId());
            
            // Validate notification ID
            validateNotificationId(notification.getNotificationId());
            
            // Validate recipient information
            validateRecipientInfo(notification.getRecipient());
            
            // Convert attempts with error handling
            List<NotificationAttemptEntity> attemptEntities = convertAttempts(notification.getAttempts());
            
            // Convert template variables with null safety
            Map<String, Object> templateDataMap = convertTemplateVariables(notification.getTemplateVariables());
            
            NotificationEntity entity = new NotificationEntity(
                notification.getNotificationId().value(),
                notification.getRecipient().email(),
                notification.getRecipient().phoneNumber(),
                notification.getRecipient().getFullName(),
                notification.getRecipient().customerId(),
                notification.getNotificationType(),
                notification.getSubject(),
                notification.getContent(),
                templateDataMap,
                notification.getOverallStatus(),
                null, // orderId - not available in current domain model
                null, // correlationId - not available in current domain model  
                new String[0], // preferredChannels - not available in current domain model
                notification.getAttemptCount(),
                attemptEntities
            );
            
            logger.debug("Successfully converted notification to entity: {}", notification.getNotificationId());
            return entity;
            
        } catch (Exception e) {
            logger.error("Failed to convert notification to entity: {}", notification.getNotificationId(), e);
            throw new IllegalArgumentException("Failed to convert notification to entity", e);
        }
    }
    
    /**
     * Convert persistence entity to domain notification
     * 
     * @param entity notification entity
     * @return domain notification
     * @throws IllegalArgumentException if entity contains invalid data
     */
    public Notification toDomain(NotificationEntity entity) {
        if (entity == null) {
            logger.debug("Received null entity for domain conversion");
            return null;
        }
        
        try {
            logger.debug("Converting entity to domain notification: {}", entity.getNotificationId());
            
            // Validate entity data
            validateEntityData(entity);
            
            // Convert recipient information with error handling
            RecipientInfo recipientInfo = convertRecipientInfo(entity);
            
            // Convert template data with null safety
            Map<String, String> templateVariables = convertEntityTemplateData(entity.getTemplateData());
            
            // Reconstruct notification ID
            NotificationId notificationId = NotificationId.of(entity.getNotificationId());
            
            Notification notification = Notification.create(
                notificationId,
                entity.getNotificationType(),
                recipientInfo,
                entity.getSubject(),
                entity.getContent(),
                templateVariables,
                null, // idempotencyKey - not available in entity
                null  // correlationId - not available in entity
            );
            
            logger.debug("Successfully converted entity to domain notification: {}", entity.getNotificationId());
            return notification;
            
        } catch (Exception e) {
            logger.error("Failed to convert entity to domain notification: {}", entity.getNotificationId(), e);
            throw new IllegalArgumentException("Failed to convert entity to domain notification", e);
        }
    }
    
    /**
     * Convert domain notification attempt to persistence entity
     * 
     * @param attempt domain notification attempt
     * @return notification attempt entity
     */
    private NotificationAttemptEntity toAttemptEntity(NotificationAttempt attempt) {
        if (attempt == null) {
            return null;
        }
        
        try {
            // Validate attempt ID
            if (attempt.getAttemptId() == null || attempt.getAttemptId() <= 0) {
                throw new IllegalArgumentException("Invalid attempt ID: " + attempt.getAttemptId());
            }
            
            // Convert Instant to LocalDateTime with null safety
            LocalDateTime attemptedAt = convertInstantToLocalDateTime(attempt.getAttemptedAt());
            LocalDateTime deliveredAt = convertInstantToLocalDateTime(attempt.getDeliveredAt());
            
            return new NotificationAttemptEntity(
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
                attempt.getDeliveryDurationMs() != null ? attempt.getDeliveryDurationMs().intValue() : 0,
                null // correlationId - not available in current domain model
            );
            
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
     */
    public NotificationAttempt toDomainAttempt(NotificationAttemptEntity entity, NotificationId notificationId) {
        if (entity == null) {
            return null;
        }
        
        try {
            // Validate attempt entity data
            if (entity.getAttemptId() == null || entity.getAttemptId() <= 0) {
                throw new IllegalArgumentException("Invalid attempt ID in entity: " + entity.getAttemptId());
            }
            
            NotificationAttempt attempt = NotificationAttempt.create(
                entity.getAttemptId(),
                notificationId,
                entity.getChannel(),
                entity.getProvider(),
                entity.getAttemptNumber()
            );
            
            // Set status and timing information if available
            if (entity.getStatus() != null) {
                // Note: This would require additional methods in the domain model
                // to set status and timing information from persistence
            }
            
            return attempt;
            
        } catch (Exception e) {
            logger.error("Failed to convert attempt entity to domain: {}", entity.getAttemptId(), e);
            throw new IllegalArgumentException("Failed to convert attempt entity to domain", e);
        }
    }
    
    // Validation methods
    
    /**
     * Validate notification ID
     */
    private void validateNotificationId(NotificationId notificationId) {
        if (notificationId == null || notificationId.value() == null || notificationId.value() <= 0) {
            throw new IllegalArgumentException("Invalid notification ID: " + notificationId);
        }
    }
    
    /**
     * Validate recipient information
     */
    private void validateRecipientInfo(RecipientInfo recipientInfo) {
        if (recipientInfo == null) {
            throw new IllegalArgumentException("Recipient info cannot be null");
        }
        if (recipientInfo.customerId() == null || recipientInfo.customerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer ID: " + recipientInfo.customerId());
        }
        if (recipientInfo.email() == null || recipientInfo.email().trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient email cannot be null or empty");
        }
    }
    
    /**
     * Validate entity data
     */
    private void validateEntityData(NotificationEntity entity) {
        if (entity.getNotificationId() == null || entity.getNotificationId() <= 0) {
            throw new IllegalArgumentException("Invalid notification ID in entity: " + entity.getNotificationId());
        }
        if (entity.getRecipientUserId() == null || entity.getRecipientUserId() <= 0) {
            throw new IllegalArgumentException("Invalid recipient user ID in entity: " + entity.getRecipientUserId());
        }
        if (entity.getRecipientEmail() == null || entity.getRecipientEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient email cannot be null or empty in entity");
        }
    }
    
    // Conversion utility methods
    
    /**
     * Convert attempts list with error handling
     */
    private List<NotificationAttemptEntity> convertAttempts(List<NotificationAttempt> attempts) {
        if (attempts == null) {
            return new ArrayList<>();
        }
        
        return attempts.stream()
            .filter(Objects::nonNull)
            .map(this::toAttemptEntity)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert template variables from String to Object map
     */
    private Map<String, Object> convertTemplateVariables(Map<String, String> templateVariables) {
        Map<String, Object> templateDataMap = new HashMap<>();
        if (templateVariables != null) {
            templateVariables.forEach((key, value) -> {
                if (key != null) {
                    templateDataMap.put(key, value);
                }
            });
        }
        return templateDataMap;
    }
    
    /**
     * Convert template data from Object to String map
     */
    private Map<String, String> convertEntityTemplateData(Map<String, Object> templateData) {
        Map<String, String> templateVariables = new HashMap<>();
        if (templateData != null) {
            templateData.forEach((key, value) -> {
                if (key != null) {
                    templateVariables.put(key, value != null ? value.toString() : null);
                }
            });
        }
        return templateVariables;
    }
    
    /**
     * Convert recipient information from entity with error handling
     */
    private RecipientInfo convertRecipientInfo(NotificationEntity entity) {
        String fullName = entity.getRecipientName();
        String firstName = "Unknown";
        String lastName = "";
        
        if (fullName != null && !fullName.trim().isEmpty()) {
            String[] nameParts = fullName.trim().split("\\s+");
            firstName = nameParts[0];
            if (nameParts.length > 1) {
                lastName = String.join(" ", java.util.Arrays.copyOfRange(nameParts, 1, nameParts.length));
            }
        }
        
        return RecipientInfo.of(
            entity.getRecipientUserId(),
            entity.getRecipientEmail(),
            entity.getRecipientPhone(),
            firstName,
            lastName,
            "en" // default language
        );
    }
    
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
     * Batch convert multiple entities to domain objects
     * 
     * @param entities list of notification entities
     * @return list of domain notifications
     */
    public List<Notification> toDomainList(List<NotificationEntity> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }
        
        return entities.stream()
            .filter(Objects::nonNull)
            .map(this::toDomain)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * Batch convert multiple domain objects to entities
     * 
     * @param notifications list of domain notifications
     * @return list of notification entities
     */
    public List<NotificationEntity> toEntityList(List<Notification> notifications) {
        if (notifications == null) {
            return new ArrayList<>();
        }
        
        return notifications.stream()
            .filter(Objects::nonNull)
            .map(this::toEntity)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
}