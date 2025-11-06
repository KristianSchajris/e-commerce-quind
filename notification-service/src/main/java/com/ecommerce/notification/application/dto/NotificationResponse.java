package com.ecommerce.notification.application.dto;

import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification Response DTO
 * 
 * Data Transfer Object for notification responses.
 * Contains notification information returned to clients.
 */
public record NotificationResponse(
    String notificationId,
    String recipientEmail,
    String recipientPhone,
    String recipientName,
    NotificationType notificationType,
    String subject,
    String content,
    DeliveryStatus status,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime updatedAt,
    
    int attemptCount,
    String correlationId,
    String orderId,
    List<ChannelDeliveryDto> channelDeliveries
) {
    
    /**
     * Channel Delivery DTO
     */
    public record ChannelDeliveryDto(
        String channel,
        String provider,
        boolean success,
        String externalMessageId,
        String errorCode,
        String errorMessage,
        int deliveryTimeMs,
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime attemptedAt
    ) {}
    
    /**
     * Create success response
     */
    public static NotificationResponse success(
            String notificationId,
            String recipientEmail,
            String recipientPhone,
            String recipientName,
            NotificationType notificationType,
            String subject,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int attemptCount,
            String correlationId,
            String orderId,
            List<ChannelDeliveryDto> channelDeliveries) {
        return new NotificationResponse(
            notificationId,
            recipientEmail,
            recipientPhone,
            recipientName,
            notificationType,
            subject,
            content,
            DeliveryStatus.DELIVERED,
            createdAt,
            updatedAt,
            attemptCount,
            correlationId,
            orderId,
            channelDeliveries
        );
    }
    
    /**
     * Create partial success response
     */
    public static NotificationResponse partialSuccess(
            String notificationId,
            String recipientEmail,
            String recipientPhone,
            String recipientName,
            NotificationType notificationType,
            String subject,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int attemptCount,
            String correlationId,
            String orderId,
            List<ChannelDeliveryDto> channelDeliveries) {
        return new NotificationResponse(
            notificationId,
            recipientEmail,
            recipientPhone,
            recipientName,
            notificationType,
            subject,
            content,
            DeliveryStatus.SENT,
            createdAt,
            updatedAt,
            attemptCount,
            correlationId,
            orderId,
            channelDeliveries
        );
    }
    
    /**
     * Create failure response
     */
    public static NotificationResponse failure(
            String notificationId,
            String recipientEmail,
            String recipientPhone,
            String recipientName,
            NotificationType notificationType,
            String subject,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int attemptCount,
            String correlationId,
            String orderId,
            List<ChannelDeliveryDto> channelDeliveries) {
        return new NotificationResponse(
            notificationId,
            recipientEmail,
            recipientPhone,
            recipientName,
            notificationType,
            subject,
            content,
            DeliveryStatus.FAILED,
            createdAt,
            updatedAt,
            attemptCount,
            correlationId,
            orderId,
            channelDeliveries
        );
    }
    
    /**
     * Create processing response
     */
    public static NotificationResponse processing(
            String notificationId,
            String recipientEmail,
            String recipientPhone,
            String recipientName,
            NotificationType notificationType,
            String subject,
            String content,
            LocalDateTime createdAt,
            int attemptCount,
            String correlationId,
            String orderId) {
        return new NotificationResponse(
            notificationId,
            recipientEmail,
            recipientPhone,
            recipientName,
            notificationType,
            subject,
            content,
            DeliveryStatus.PENDING,
            createdAt,
            createdAt,
            attemptCount,
            correlationId,
            orderId,
            List.of()
        );
    }
}