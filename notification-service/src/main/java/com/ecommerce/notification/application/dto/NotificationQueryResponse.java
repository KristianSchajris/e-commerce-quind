package com.ecommerce.notification.application.dto;

import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Notification Query Response DTO
 * 
 * Data Transfer Object for notification query responses.
 * Contains detailed notification information including all attempts.
 */
public record NotificationQueryResponse(
    String notificationId,
    String recipientEmail,
    String recipientPhone,
    String recipientName,
    String recipientUserId,
    NotificationType notificationType,
    String subject,
    String content,
    Map<String, Object> templateData,
    DeliveryStatus status,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime updatedAt,
    
    int attemptCount,
    String correlationId,
    String orderId,
    List<NotificationAttemptDto> attempts
) {
    
    /**
     * Notification Attempt DTO
     */
    public record NotificationAttemptDto(
        String attemptId,
        int attemptNumber,
        String channel,
        String provider,
        DeliveryStatus status,
        String externalMessageId,
        String errorCode,
        String errorMessage,
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime attemptedAt,
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime deliveredAt,
        
        int processingTimeMs
    ) {}
}