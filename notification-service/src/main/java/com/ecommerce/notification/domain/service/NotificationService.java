package com.ecommerce.notification.domain.service;

import com.ecommerce.notification.domain.aggregate.Notification;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import com.ecommerce.notification.domain.valueobject.RecipientInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Notification Service Domain Service
 * 
 * Domain service that handles notification processing and delivery logic.
 * Simulates notification delivery with configurable success rates and providers.
 * 
 * Design Patterns Applied:
 * - Domain Service Pattern: Encapsulates domain logic that doesn't belong to entities
 * - Strategy Pattern: Different delivery strategies per channel
 * - Template Method Pattern: Common delivery flow with channel-specific implementations
 * 
 * Domain Layer:
 * - Contains business logic for notification delivery
 * - Simulates real notification provider behavior
 * - Implements idempotency and retry logic
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    private static final double DEFAULT_SUCCESS_RATE = 0.90; // 90% success rate
    private static final int MIN_DELIVERY_TIME_MS = 100;
    private static final int MAX_DELIVERY_TIME_MS = 2000;
    
    private final Random random = new Random();
    private final double successRate;
    private final Map<String, String> deliveryProviders;
    
    /**
     * Constructor with default configuration
     */
    public NotificationService() {
        this.successRate = DEFAULT_SUCCESS_RATE;
        this.deliveryProviders = initializeDeliveryProviders();
    }
    
    /**
     * Constructor with configurable success rate
     * 
     * @param successRate success rate between 0.0 and 1.0
     */
    public NotificationService(double successRate) {
        if (successRate < 0.0 || successRate > 1.0) {
            throw new IllegalArgumentException("Success rate must be between 0.0 and 1.0");
        }
        this.successRate = successRate;
        this.deliveryProviders = initializeDeliveryProviders();
    }
    
    /**
     * Send notification via all supported channels
     * 
     * @param notification notification to send
     * @param correlationId correlation ID for tracing
     * @return delivery result
     */
    public Mono<NotificationDeliveryResult> sendNotification(Notification notification, String correlationId) {
        logger.info("Sending notification: {} of type: {} with correlation ID: {}", 
            notification.getNotificationId(), notification.getNotificationType(), correlationId);
        
        String[] channels = notification.getNotificationType().getDeliveryChannels();
        
        return Mono.fromCallable(() -> {
            NotificationDeliveryResult result = new NotificationDeliveryResult(notification.getNotificationId());
            
            for (String channel : channels) {
                if (notification.canSendViaChannel(channel)) {
                    ChannelDeliveryResult channelResult = sendViaChannel(notification, channel, correlationId);
                    result.addChannelResult(channel, channelResult);
                } else {
                    logger.debug("Skipping channel {} for notification {} - not supported for recipient", 
                        channel, notification.getNotificationId());
                    result.addChannelResult(channel, ChannelDeliveryResult.skipped(channel, "Recipient does not support this channel"));
                }
            }
            
            return result;
        });
    }
    
    /**
     * Send notification via specific channel
     * 
     * @param notification notification to send
     * @param channel delivery channel
     * @param correlationId correlation ID
     * @return channel delivery result
     */
    public ChannelDeliveryResult sendViaChannel(Notification notification, String channel, String correlationId) {
        logger.debug("Sending notification {} via channel: {}", notification.getNotificationId(), channel);
        
        try {
            String provider = getProviderForChannel(channel);
            String externalMessageId = generateExternalMessageId(channel);
            
            // Simulate delivery processing
            boolean success = simulateDelivery(notification, channel);
            int deliveryTime = calculateDeliveryTime(channel);
            
            // Simulate processing delay
            Thread.sleep(deliveryTime);
            
            if (success) {
                // Mark as sent in the notification
                notification.sendViaChannel(channel, provider, externalMessageId, correlationId, null);
                
                // Simulate delivery confirmation (in real implementation, this would come from webhooks)
                if (shouldSimulateDeliveryConfirmation(channel)) {
                    Long attemptId = notification.getAttempts().get(notification.getAttempts().size() - 1).getAttemptId();
                    notification.markDeliverySuccessful(attemptId, correlationId);
                }
                
                return ChannelDeliveryResult.success(channel, provider, externalMessageId, deliveryTime);
            } else {
                NotificationError error = generateNotificationError(channel, notification.getRecipient());
                
                // Try to send first, then mark as failed
                try {
                    notification.sendViaChannel(channel, provider, externalMessageId, correlationId, null);
                    Long attemptId = notification.getAttempts().get(notification.getAttempts().size() - 1).getAttemptId();
                    notification.markDeliveryFailed(attemptId, error.getErrorCode(), error.getErrorMessage(), correlationId, null);
                } catch (Exception e) {
                    // If sending fails immediately, create a failed attempt
                    logger.debug("Immediate send failure for notification {} via {}: {}", 
                        notification.getNotificationId(), channel, e.getMessage());
                }
                
                return ChannelDeliveryResult.failure(channel, provider, error.getErrorCode(), error.getErrorMessage(), deliveryTime);
            }
            
        } catch (Exception e) {
            logger.error("Error sending notification {} via channel {}", notification.getNotificationId(), channel, e);
            return ChannelDeliveryResult.failure(channel, "UNKNOWN", "PROCESSING_ERROR", "Unexpected error during delivery", 0);
        }
    }
    
    /**
     * Retry notification delivery for specific channel
     * 
     * @param notification notification to retry
     * @param channel delivery channel
     * @param correlationId correlation ID
     * @return retry result
     */
    public Mono<ChannelDeliveryResult> retryNotification(Notification notification, String channel, String correlationId) {
        logger.info("Retrying notification: {} via channel: {} with correlation ID: {}", 
            notification.getNotificationId(), channel, correlationId);
        
        return Mono.fromCallable(() -> {
            if (!notification.canRetryDelivery(channel)) {
                return ChannelDeliveryResult.failure(channel, "RETRY_LIMIT", "RETRY_LIMIT_EXCEEDED", 
                    "Maximum retry attempts exceeded", 0);
            }
            
            // Initiate retry
            String provider = getProviderForChannel(channel);
            boolean retryInitiated = notification.retryDelivery(channel, provider, correlationId);
            
            if (!retryInitiated) {
                return ChannelDeliveryResult.failure(channel, provider, "RETRY_FAILED", 
                    "Could not initiate retry", 0);
            }
            
            // Send via channel
            return sendViaChannel(notification, channel, correlationId);
        });
    }
    
    /**
     * Simulate delivery processing
     * 
     * @param notification notification being delivered
     * @param channel delivery channel
     * @return true if delivery should succeed
     */
    private boolean simulateDelivery(Notification notification, String channel) {
        double channelSuccessRate = getChannelSuccessRate(channel);
        double typeModifier = getTypeSuccessModifier(notification.getNotificationType());
        double recipientModifier = getRecipientSuccessModifier(notification.getRecipient(), channel);
        
        double finalSuccessRate = channelSuccessRate * typeModifier * recipientModifier;
        
        return random.nextDouble() < finalSuccessRate;
    }
    
    /**
     * Get success rate for delivery channel
     * 
     * @param channel delivery channel
     * @return success rate modifier
     */
    private double getChannelSuccessRate(String channel) {
        return switch (channel.toUpperCase()) {
            case "EMAIL" -> successRate * 0.95; // Email has high success rate
            case "SMS" -> successRate * 0.90; // SMS slightly lower due to carrier issues
            case "PUSH" -> successRate * 0.85; // Push notifications can fail due to device issues
            default -> successRate * 0.80;
        };
    }
    
    /**
     * Get success rate modifier for notification type
     * 
     * @param notificationType notification type
     * @return success rate modifier
     */
    private double getTypeSuccessModifier(NotificationType notificationType) {
        if (notificationType.isTransactional()) {
            return 1.05; // Transactional notifications get priority
        } else {
            return 0.95; // Promotional notifications may be filtered
        }
    }
    
    /**
     * Get success rate modifier for recipient
     * 
     * @param recipient recipient information
     * @param channel delivery channel
     * @return success rate modifier
     */
    private double getRecipientSuccessModifier(RecipientInfo recipient, String channel) {
        // Simulate recipient-specific factors
        return switch (channel.toUpperCase()) {
            case "EMAIL" -> recipient.email().contains("@gmail.com") ? 1.02 : 1.0; // Gmail has better delivery
            case "SMS" -> recipient.hasPhoneNumber() ? 1.0 : 0.0; // Can't send SMS without phone
            case "PUSH" -> 0.98; // Some devices may not receive push notifications
            default -> 1.0;
        };
    }
    
    /**
     * Calculate delivery time for channel
     * 
     * @param channel delivery channel
     * @return delivery time in milliseconds
     */
    private int calculateDeliveryTime(String channel) {
        int baseTime = switch (channel.toUpperCase()) {
            case "EMAIL" -> 500; // Email is relatively fast
            case "SMS" -> 1000; // SMS takes longer due to carrier processing
            case "PUSH" -> 200; // Push notifications are fastest
            default -> 1000;
        };
        
        return baseTime + random.nextInt(MAX_DELIVERY_TIME_MS - MIN_DELIVERY_TIME_MS);
    }
    
    /**
     * Check if delivery confirmation should be simulated
     * 
     * @param channel delivery channel
     * @return true if confirmation should be simulated
     */
    private boolean shouldSimulateDeliveryConfirmation(String channel) {
        return switch (channel.toUpperCase()) {
            case "EMAIL" -> random.nextDouble() < 0.8; // 80% of emails get delivery confirmation
            case "SMS" -> random.nextDouble() < 0.9; // 90% of SMS get delivery confirmation
            case "PUSH" -> random.nextDouble() < 0.7; // 70% of push notifications get confirmation
            default -> false;
        };
    }
    
    /**
     * Generate notification error for failed delivery
     * 
     * @param channel delivery channel
     * @param recipient recipient information
     * @return notification error
     */
    private NotificationError generateNotificationError(String channel, RecipientInfo recipient) {
        String[] errorCodes = getErrorCodesForChannel(channel);
        String errorCode = errorCodes[random.nextInt(errorCodes.length)];
        String errorMessage = getErrorMessage(errorCode, channel);
        
        return new NotificationError(errorCode, errorMessage);
    }
    
    /**
     * Get possible error codes for delivery channel
     * 
     * @param channel delivery channel
     * @return array of error codes
     */
    private String[] getErrorCodesForChannel(String channel) {
        return switch (channel.toUpperCase()) {
            case "EMAIL" -> new String[]{"INVALID_EMAIL", "BLOCKED_RECIPIENT", "SPAM_FILTER", "MAILBOX_FULL"};
            case "SMS" -> new String[]{"INVALID_PHONE", "CARRIER_BLOCKED", "RATE_LIMITED", "NETWORK_ERROR"};
            case "PUSH" -> new String[]{"DEVICE_OFFLINE", "APP_UNINSTALLED", "PERMISSION_DENIED", "TOKEN_EXPIRED"};
            default -> new String[]{"UNKNOWN_ERROR"};
        };
    }
    
    /**
     * Get error message for error code
     * 
     * @param errorCode error code
     * @param channel delivery channel
     * @return human-readable error message
     */
    private String getErrorMessage(String errorCode, String channel) {
        return switch (errorCode) {
            case "INVALID_EMAIL" -> "Invalid email address format";
            case "BLOCKED_RECIPIENT" -> "Recipient has blocked notifications";
            case "SPAM_FILTER" -> "Message blocked by spam filter";
            case "MAILBOX_FULL" -> "Recipient mailbox is full";
            case "INVALID_PHONE" -> "Invalid phone number format";
            case "CARRIER_BLOCKED" -> "Message blocked by carrier";
            case "RATE_LIMITED" -> "Rate limit exceeded for delivery";
            case "NETWORK_ERROR" -> "Network error during delivery";
            case "DEVICE_OFFLINE" -> "Recipient device is offline";
            case "APP_UNINSTALLED" -> "Application is not installed on device";
            case "PERMISSION_DENIED" -> "Notification permission denied";
            case "TOKEN_EXPIRED" -> "Device token has expired";
            default -> "Notification delivery failed";
        };
    }
    
    /**
     * Get delivery provider for channel
     * 
     * @param channel delivery channel
     * @return provider name
     */
    private String getProviderForChannel(String channel) {
        return deliveryProviders.getOrDefault(channel.toUpperCase(), "UNKNOWN");
    }
    
    /**
     * Generate external message ID
     * 
     * @param channel delivery channel
     * @return external message ID
     */
    private String generateExternalMessageId(String channel) {
        String prefix = switch (channel.toUpperCase()) {
            case "EMAIL" -> "EMAIL_";
            case "SMS" -> "SMS_";
            case "PUSH" -> "PUSH_";
            default -> "MSG_";
        };
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Initialize delivery providers
     * 
     * @return map of channel to provider
     */
    private Map<String, String> initializeDeliveryProviders() {
        Map<String, String> providers = new HashMap<>();
        providers.put("EMAIL", "SENDGRID");
        providers.put("SMS", "TWILIO");
        providers.put("PUSH", "FCM");
        return providers;
    }
    
    /**
     * Notification Delivery Result
     */
    public static class NotificationDeliveryResult {
        private final com.ecommerce.notification.domain.valueobject.NotificationId notificationId;
        private final Map<String, ChannelDeliveryResult> channelResults;
        
        public NotificationDeliveryResult(com.ecommerce.notification.domain.valueobject.NotificationId notificationId) {
            this.notificationId = notificationId;
            this.channelResults = new HashMap<>();
        }
        
        public void addChannelResult(String channel, ChannelDeliveryResult result) {
            channelResults.put(channel, result);
        }
        
        public boolean hasAnySuccess() {
            return channelResults.values().stream().anyMatch(ChannelDeliveryResult::isSuccess);
        }
        
        public boolean hasAllFailed() {
            return channelResults.values().stream().allMatch(result -> !result.isSuccess());
        }
        
        public com.ecommerce.notification.domain.valueobject.NotificationId getNotificationId() { return notificationId; }
        public Map<String, ChannelDeliveryResult> getChannelResults() { return channelResults; }
    }
    
    /**
     * Channel Delivery Result
     */
    public static class ChannelDeliveryResult {
        private final String channel;
        private final String provider;
        private final boolean success;
        private final String externalMessageId;
        private final String errorCode;
        private final String errorMessage;
        private final int deliveryTimeMs;
        
        private ChannelDeliveryResult(String channel, String provider, boolean success, 
                                    String externalMessageId, String errorCode, String errorMessage, int deliveryTimeMs) {
            this.channel = channel;
            this.provider = provider;
            this.success = success;
            this.externalMessageId = externalMessageId;
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
            this.deliveryTimeMs = deliveryTimeMs;
        }
        
        public static ChannelDeliveryResult success(String channel, String provider, String externalMessageId, int deliveryTimeMs) {
            return new ChannelDeliveryResult(channel, provider, true, externalMessageId, null, null, deliveryTimeMs);
        }
        
        public static ChannelDeliveryResult failure(String channel, String provider, String errorCode, String errorMessage, int deliveryTimeMs) {
            return new ChannelDeliveryResult(channel, provider, false, null, errorCode, errorMessage, deliveryTimeMs);
        }
        
        public static ChannelDeliveryResult skipped(String channel, String reason) {
            return new ChannelDeliveryResult(channel, "NONE", false, null, "SKIPPED", reason, 0);
        }
        
        public boolean isSuccess() { return success; }
        public String getChannel() { return channel; }
        public String getProvider() { return provider; }
        public String getExternalMessageId() { return externalMessageId; }
        public String getErrorCode() { return errorCode; }
        public String getErrorMessage() { return errorMessage; }
        public int getDeliveryTimeMs() { return deliveryTimeMs; }
    }
    
    /**
     * Notification Error
     */
    private static class NotificationError {
        private final String errorCode;
        private final String errorMessage;
        
        public NotificationError(String errorCode, String errorMessage) {
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
        }
        
        public String getErrorCode() { return errorCode; }
        public String getErrorMessage() { return errorMessage; }
    }
}