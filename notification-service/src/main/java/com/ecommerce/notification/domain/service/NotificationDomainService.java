package com.ecommerce.notification.domain.service;

import com.ecommerce.notification.domain.aggregate.Notification;
import reactor.core.publisher.Mono;

/**
 * Notification Domain Service Interface
 * 
 * Domain service interface that defines the contract for notification processing and delivery logic.
 * This interface is free from infrastructure dependencies and focuses on domain operations.
 * 
 * Domain Layer:
 * - Domain service contract
 * - Business logic interface
 * - Technology-agnostic operations
 */
public interface NotificationDomainService {
    
    /**
     * Send notification via all supported channels
     * 
     * @param notification notification to send
     * @param correlationId correlation ID for tracing
     * @return delivery result
     */
    Mono<NotificationDeliveryResult> sendNotification(Notification notification, String correlationId);
    
    /**
     * Retry notification delivery for specific channel
     * 
     * @param notification notification to retry
     * @param channel delivery channel
     * @param correlationId correlation ID
     * @return retry result
     */
    Mono<ChannelDeliveryResult> retryNotification(Notification notification, String channel, String correlationId);
    
    /**
     * Configure notification service behavior
     * 
     * @param config service configuration
     */
    void configure(NotificationServiceConfig config);
    
    /**
     * Get current service configuration
     * 
     * @return current configuration
     */
    NotificationServiceConfig getConfiguration();
    
    /**
     * Notification Service Configuration
     * 
     * Configuration for notification service behavior
     */
    interface NotificationServiceConfig {
        
        /**
         * Get default success rate
         * 
         * @return success rate between 0.0 and 1.0
         */
        double getDefaultSuccessRate();
        
        /**
         * Get minimum delivery time
         * 
         * @return minimum delivery time in milliseconds
         */
        int getMinDeliveryTime();
        
        /**
         * Get maximum delivery time
         * 
         * @return maximum delivery time in milliseconds
         */
        int getMaxDeliveryTime();
        
        /**
         * Check if delivery confirmation simulation is enabled
         * 
         * @return true if enabled
         */
        boolean isDeliveryConfirmationEnabled();
        
        /**
         * Get maximum retry attempts per channel
         * 
         * @return maximum retry attempts
         */
        int getMaxRetryAttempts();
    }
    
    /**
     * Notification Delivery Result
     * 
     * Result of notification delivery across all channels
     */
    interface NotificationDeliveryResult {
        
        /**
         * Get notification ID
         * 
         * @return notification ID
         */
        com.ecommerce.notification.domain.valueobject.NotificationId getNotificationId();
        
        /**
         * Get channel delivery results
         * 
         * @return map of channel to delivery result
         */
        java.util.Map<String, ChannelDeliveryResult> getChannelResults();
        
        /**
         * Check if any channel succeeded
         * 
         * @return true if at least one channel succeeded
         */
        boolean hasAnySuccess();
        
        /**
         * Check if all channels failed
         * 
         * @return true if all channels failed
         */
        boolean hasAllFailed();
        
        /**
         * Add channel delivery result
         * 
         * @param channel delivery channel
         * @param result channel delivery result
         */
        void addChannelResult(String channel, ChannelDeliveryResult result);
    }
    
    /**
     * Channel Delivery Result
     * 
     * Result of delivery for a specific channel
     */
    interface ChannelDeliveryResult {
        
        /**
         * Check if delivery was successful
         * 
         * @return true if successful
         */
        boolean isSuccess();
        
        /**
         * Get delivery channel
         * 
         * @return delivery channel
         */
        String getChannel();
        
        /**
         * Get provider name
         * 
         * @return provider name
         */
        String getProvider();
        
        /**
         * Get external message ID
         * 
         * @return external message ID or null if failed
         */
        String getExternalMessageId();
        
        /**
         * Get error code
         * 
         * @return error code or null if successful
         */
        String getErrorCode();
        
        /**
         * Get error message
         * 
         * @return error message or null if successful
         */
        String getErrorMessage();
        
        /**
         * Get delivery time
         * 
         * @return delivery time in milliseconds
         */
        int getDeliveryTimeMs();
    }
}