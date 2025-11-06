package com.ecommerce.notification.application.dto;

import com.ecommerce.notification.domain.valueobject.NotificationType;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * Send Notification Request DTO
 * 
 * Data Transfer Object for notification sending requests.
 * Contains all necessary information to send a notification.
 */
public record SendNotificationRequest(
    @NotNull(message = "Recipient email cannot be null")
    String recipientEmail,
    
    String recipientPhone,
    String recipientName,
    String recipientUserId,
    
    @NotNull(message = "Notification type cannot be null")
    NotificationType notificationType,
    
    @NotNull(message = "Subject cannot be null")
    String subject,
    
    @NotNull(message = "Content cannot be null")
    String content,
    
    Map<String, Object> templateData,
    String correlationId,
    String orderId,
    String[] preferredChannels
) {
    
    /**
     * Constructor with validation
     */
    public SendNotificationRequest {
        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient email cannot be null or empty");
        }
        if (notificationType == null) {
            throw new IllegalArgumentException("Notification type cannot be null");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be null or empty");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content cannot be null or empty");
        }
    }
}