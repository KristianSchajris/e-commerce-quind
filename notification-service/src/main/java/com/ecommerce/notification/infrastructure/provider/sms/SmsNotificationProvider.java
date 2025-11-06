package com.ecommerce.notification.infrastructure.provider.sms;

import com.ecommerce.notification.infrastructure.provider.base.BaseNotificationProvider;
import com.ecommerce.notification.infrastructure.provider.base.NotificationProviderConfig;
import com.ecommerce.notification.infrastructure.provider.base.ProviderValidationException;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * SMS Notification Provider
 * 
 * Implementation of SMS notification provider using Twilio simulation.
 * Extends BaseNotificationProvider for common functionality.
 * 
 * Infrastructure Layer:
 * - External provider implementation
 * - SMS delivery simulation
 * - Twilio integration (simulated)
 */
@Component
public class SmsNotificationProvider extends BaseNotificationProvider {
    
    private static final String CHANNEL = "SMS";
    private static final String PROVIDER_NAME = "TWILIO";
    private static final double SUCCESS_RATE = 0.90; // 90% success rate for SMS
    private static final int MIN_PROCESSING_TIME = 500;
    private static final int MAX_PROCESSING_TIME = 2000;
    
    /**
     * Constructor with default configuration
     */
    public SmsNotificationProvider() {
        super(createSmsConfig());
    }
    
    /**
     * Create SMS provider configuration
     * 
     * @return SMS provider configuration
     */
    private static NotificationProviderConfig createSmsConfig() {
        return new NotificationProviderConfig(
            PROVIDER_NAME,
            CHANNEL,
            SUCCESS_RATE,
            MIN_PROCESSING_TIME,
            MAX_PROCESSING_TIME,
            Map.of(
                "healthCheckSuccessRate", 0.98,
                "deliveryConfirmationRate", 0.90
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
        return request.recipientPhone();
    }
    
    @Override
    protected void validateChannelSpecificRequest(NotificationSendRequest request) {
        if (request.recipientPhone() == null || request.recipientPhone().trim().isEmpty()) {
            throw new ProviderValidationException("Phone number is required for SMS notifications", PROVIDER_NAME, CHANNEL);
        }
        
        if (!isValidPhoneFormat(request.recipientPhone())) {
            throw new ProviderValidationException("Invalid phone number format: " + request.recipientPhone(), PROVIDER_NAME, CHANNEL);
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
            String errorCode = generateSmsErrorCode();
            String errorMessage = getSmsErrorMessage(errorCode);
            return NotificationSendResult.failure(errorCode, errorMessage, processingTime);
        }
    }
    
    @Override
    protected String getProviderPrefix() {
        return "SM";
    }
    
    @Override
    protected double getHealthCheckSuccessRate() {
        return getConfig().getProviderSpecificConfig("healthCheckSuccessRate", 0.98);
    }
    
    /**
     * Validate phone number format
     * 
     * @param phone phone number to validate
     * @return true if valid format
     */
    private boolean isValidPhoneFormat(String phone) {
        // Simple phone validation - in production use proper phone validation library
        String cleanPhone = phone.replaceAll("[^0-9+]", "");
        return cleanPhone.length() >= 10 && cleanPhone.length() <= 15;
    }
    
    /**
     * Generate SMS error code
     * 
     * @return random SMS error code
     */
    private String generateSmsErrorCode() {
        String[] errorCodes = {
            "INVALID_PHONE",
            "CARRIER_BLOCKED",
            "RATE_LIMITED",
            "NETWORK_ERROR",
            "INSUFFICIENT_BALANCE",
            "PROVIDER_ERROR"
        };
        return errorCodes[random.nextInt(errorCodes.length)];
    }
    
    /**
     * Get SMS error message
     * 
     * @param errorCode error code
     * @return human-readable error message
     */
    private String getSmsErrorMessage(String errorCode) {
        return switch (errorCode) {
            case "INVALID_PHONE" -> "Invalid phone number format";
            case "CARRIER_BLOCKED" -> "Message blocked by carrier";
            case "RATE_LIMITED" -> "Rate limit exceeded for SMS sending";
            case "NETWORK_ERROR" -> "Network error during SMS delivery";
            case "INSUFFICIENT_BALANCE" -> "Insufficient balance in Twilio account";
            case "PROVIDER_ERROR" -> "Twilio service temporarily unavailable";
            default -> "SMS delivery failed";
        };
    }
}