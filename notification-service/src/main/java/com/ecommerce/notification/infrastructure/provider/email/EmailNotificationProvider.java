package com.ecommerce.notification.infrastructure.provider.email;

import com.ecommerce.notification.infrastructure.provider.base.BaseNotificationProvider;
import com.ecommerce.notification.infrastructure.provider.base.NotificationProviderConfig;
import com.ecommerce.notification.infrastructure.provider.base.ProviderValidationException;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Email Notification Provider
 * 
 * Implementation of email notification provider using SendGrid simulation.
 * Extends BaseNotificationProvider for common functionality.
 * 
 * Infrastructure Layer:
 * - External provider implementation
 * - Email delivery simulation
 * - SendGrid integration (simulated)
 */
@Component
public class EmailNotificationProvider extends BaseNotificationProvider {
    
    private static final String CHANNEL = "EMAIL";
    private static final String PROVIDER_NAME = "SENDGRID";
    private static final double SUCCESS_RATE = 0.95; // 95% success rate for email
    private static final int MIN_PROCESSING_TIME = 200;
    private static final int MAX_PROCESSING_TIME = 1000;
    
    /**
     * Constructor with default configuration
     */
    public EmailNotificationProvider() {
        super(createEmailConfig());
    }
    
    /**
     * Create email provider configuration
     * 
     * @return email provider configuration
     */
    private static NotificationProviderConfig createEmailConfig() {
        return new NotificationProviderConfig(
            PROVIDER_NAME,
            CHANNEL,
            SUCCESS_RATE,
            MIN_PROCESSING_TIME,
            MAX_PROCESSING_TIME,
            Map.of(
                "healthCheckSuccessRate", 0.99,
                "deliveryConfirmationRate", 0.80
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
        return request.recipientEmail();
    }
    
    @Override
    protected void validateChannelSpecificRequest(NotificationSendRequest request) {
        if (request.recipientEmail() == null || request.recipientEmail().trim().isEmpty()) {
            throw new ProviderValidationException("Email address is required for email notifications", PROVIDER_NAME, CHANNEL);
        }
        
        if (!isValidEmailFormat(request.recipientEmail())) {
            throw new ProviderValidationException("Invalid email address format: " + request.recipientEmail(), PROVIDER_NAME, CHANNEL);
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
            String errorCode = generateEmailErrorCode();
            String errorMessage = getEmailErrorMessage(errorCode);
            return NotificationSendResult.failure(errorCode, errorMessage, processingTime);
        }
    }
    
    @Override
    protected String getProviderPrefix() {
        return "sg_";
    }
    
    @Override
    protected double getHealthCheckSuccessRate() {
        return getConfig().getProviderSpecificConfig("healthCheckSuccessRate", 0.99);
    }
    
    /**
     * Validate email address format
     * 
     * @param email email address to validate
     * @return true if valid format
     */
    private boolean isValidEmailFormat(String email) {
        // Simple email validation - in production use proper email validation library
        return email.contains("@") && email.contains(".") && email.length() > 5;
    }
    
    /**
     * Generate email error code
     * 
     * @return random email error code
     */
    private String generateEmailErrorCode() {
        String[] errorCodes = {
            "INVALID_EMAIL",
            "BLOCKED_RECIPIENT", 
            "SPAM_FILTER",
            "MAILBOX_FULL",
            "RATE_LIMITED",
            "PROVIDER_ERROR"
        };
        return errorCodes[random.nextInt(errorCodes.length)];
    }
    
    /**
     * Get email error message
     * 
     * @param errorCode error code
     * @return human-readable error message
     */
    private String getEmailErrorMessage(String errorCode) {
        return switch (errorCode) {
            case "INVALID_EMAIL" -> "Invalid email address format";
            case "BLOCKED_RECIPIENT" -> "Recipient has blocked emails from this sender";
            case "SPAM_FILTER" -> "Email blocked by spam filter";
            case "MAILBOX_FULL" -> "Recipient mailbox is full";
            case "RATE_LIMITED" -> "Rate limit exceeded for email sending";
            case "PROVIDER_ERROR" -> "SendGrid service temporarily unavailable";
            default -> "Email delivery failed";
        };
    }
}