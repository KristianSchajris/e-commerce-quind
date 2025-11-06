package com.ecommerce.notification.infrastructure.provider.push;

import com.ecommerce.notification.infrastructure.provider.base.BaseNotificationProvider;
import com.ecommerce.notification.infrastructure.provider.base.NotificationProviderConfig;
import com.ecommerce.notification.infrastructure.provider.base.ProviderValidationException;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Push Notification Provider
 * 
 * Implementation of push notification provider using FCM simulation.
 * Extends BaseNotificationProvider for common functionality.
 * 
 * Infrastructure Layer:
 * - External provider implementation
 * - Push notification delivery simulation
 * - FCM integration (simulated)
 */
@Component
public class PushNotificationProvider extends BaseNotificationProvider {
    
    private static final String CHANNEL = "PUSH";
    private static final String PROVIDER_NAME = "FCM";
    private static final double SUCCESS_RATE = 0.85; // 85% success rate for push notifications
    private static final int MIN_PROCESSING_TIME = 100;
    private static final int MAX_PROCESSING_TIME = 800;
    
    /**
     * Constructor with default configuration
     */
    public PushNotificationProvider() {
        super(createPushConfig());
    }
    
    /**
     * Create push provider configuration
     * 
     * @return push provider configuration
     */
    private static NotificationProviderConfig createPushConfig() {
        return new NotificationProviderConfig(
            PROVIDER_NAME,
            CHANNEL,
            SUCCESS_RATE,
            MIN_PROCESSING_TIME,
            MAX_PROCESSING_TIME,
            Map.of(
                "healthCheckSuccessRate", 0.97,
                "deliveryConfirmationRate", 0.70
            )
        );
    }
    
    @Override
    public String getSupportedChannel() {
        return CHANNEL;
    }
    
    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }
    
    @Override
    protected String getRecipientIdentifier(NotificationSendRequest request) {
        // For push notifications, we use email as user identifier
        return request.recipientEmail();
    }
    
    @Override
    protected void validateChannelSpecificRequest(NotificationSendRequest request) {
        // For push notifications, we need at least an email to identify the user
        if (request.recipientEmail() == null || request.recipientEmail().trim().isEmpty()) {
            throw new ProviderValidationException("User email is required for push notifications", PROVIDER_NAME, CHANNEL);
        }
        
        // In a real implementation, we would validate device tokens here
        // For simulation, we just check basic email format
        if (!isValidEmailFormat(request.recipientEmail())) {
            throw new ProviderValidationException("Invalid user email format: " + request.recipientEmail(), PROVIDER_NAME, CHANNEL);
        }
    }
    
    @Override
    protected NotificationSendResult doSendNotification(NotificationSendRequest request, int processingTime) {
        // Simulate success/failure based on configuration
        boolean success = random.nextDouble() < getConfig().getSuccessRate();
        
        if (success) {
            String externalMessageId = generateExternalMessageId();
            return NotificationSendResult.success(externalMessageId, processingTime);
        } else {
            String errorCode = generatePushErrorCode();
            String errorMessage = getPushErrorMessage(errorCode);
            return NotificationSendResult.failure(errorCode, errorMessage, processingTime);
        }
    }
    
    @Override
    protected String getProviderPrefix() {
        return "fcm_";
    }
    
    @Override
    protected double getHealthCheckSuccessRate() {
        return getConfig().getProviderSpecificConfig("healthCheckSuccessRate", 0.97);
    }
    
    /**
     * Validate email format for user identification
     * 
     * @param email email address to validate
     * @return true if valid format
     */
    private boolean isValidEmailFormat(String email) {
        // Simple email validation - in production use proper email validation library
        return email.contains("@") && email.contains(".") && email.length() > 5;
    }
    
    /**
     * Generate push notification error code
     * 
     * @return random push error code
     */
    private String generatePushErrorCode() {
        String[] errorCodes = {
            "DEVICE_OFFLINE",
            "APP_UNINSTALLED",
            "PERMISSION_DENIED",
            "TOKEN_EXPIRED",
            "RATE_LIMITED",
            "PROVIDER_ERROR"
        };
        return errorCodes[random.nextInt(errorCodes.length)];
    }
    
    /**
     * Get push notification error message
     * 
     * @param errorCode error code
     * @return human-readable error message
     */
    private String getPushErrorMessage(String errorCode) {
        return switch (errorCode) {
            case "DEVICE_OFFLINE" -> "Recipient device is offline";
            case "APP_UNINSTALLED" -> "Application is not installed on device";
            case "PERMISSION_DENIED" -> "Push notification permission denied";
            case "TOKEN_EXPIRED" -> "Device token has expired";
            case "RATE_LIMITED" -> "Rate limit exceeded for push notifications";
            case "PROVIDER_ERROR" -> "FCM service temporarily unavailable";
            default -> "Push notification delivery failed";
        };
    }
}