package com.ecommerce.notification.infrastructure.provider;

import reactor.core.publisher.Mono;

/**
 * Notification Provider Interface
 * 
 * Interface for external notification providers.
 * Defines contract for sending notifications via different channels.
 * 
 * Infrastructure Layer:
 * - External provider interface
 * - Channel-specific operations
 * - Provider abstraction
 */
public interface NotificationProvider {
    
    /**
     * Get supported channel for this provider
     * 
     * @return supported channel name
     */
    String getSupportedChannel();
    
    /**
     * Get provider name
     * 
     * @return provider name
     */
    String getProviderName();
    
    /**
     * Send notification via this provider
     * 
     * @param request notification send request
     * @return send result
     */
    Mono<NotificationSendResult> sendNotification(NotificationSendRequest request);
    
    /**
     * Check provider health
     * 
     * @return health status
     */
    Mono<Boolean> isHealthy();
    
    /**
     * Notification Send Request
     */
    record NotificationSendRequest(
        String notificationId,
        String recipientEmail,
        String recipientPhone,
        String recipientName,
        String subject,
        String content,
        String correlationId
    ) {}
    
    /**
     * Notification Send Result
     */
    record NotificationSendResult(
        boolean success,
        String externalMessageId,
        String errorCode,
        String errorMessage,
        int processingTimeMs
    ) {
        
        public static NotificationSendResult success(String externalMessageId, int processingTimeMs) {
            return new NotificationSendResult(true, externalMessageId, null, null, processingTimeMs);
        }
        
        public static NotificationSendResult failure(String errorCode, String errorMessage, int processingTimeMs) {
            return new NotificationSendResult(false, null, errorCode, errorMessage, processingTimeMs);
        }
    }
}