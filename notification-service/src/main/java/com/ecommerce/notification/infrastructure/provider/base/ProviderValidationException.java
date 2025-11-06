package com.ecommerce.notification.infrastructure.provider.base;

/**
 * Provider Validation Exception
 * 
 * Exception thrown when notification provider request validation fails.
 * Used by BaseNotificationProvider for standardized validation error handling.
 * 
 * Infrastructure Layer:
 * - Provider validation errors
 * - Request validation failures
 * - Standardized error handling
 */
public class ProviderValidationException extends RuntimeException {
    
    private final String providerName;
    private final String channel;
    
    /**
     * Constructor with message only
     * 
     * @param message validation error message
     */
    public ProviderValidationException(String message) {
        super(message);
        this.providerName = null;
        this.channel = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message validation error message
     * @param cause underlying cause
     */
    public ProviderValidationException(String message, Throwable cause) {
        super(message, cause);
        this.providerName = null;
        this.channel = null;
    }
    
    /**
     * Constructor with provider context
     * 
     * @param message validation error message
     * @param providerName name of the provider
     * @param channel notification channel
     */
    public ProviderValidationException(String message, String providerName, String channel) {
        super(message);
        this.providerName = providerName;
        this.channel = channel;
    }
    
    /**
     * Constructor with provider context and cause
     * 
     * @param message validation error message
     * @param cause underlying cause
     * @param providerName name of the provider
     * @param channel notification channel
     */
    public ProviderValidationException(String message, Throwable cause, String providerName, String channel) {
        super(message, cause);
        this.providerName = providerName;
        this.channel = channel;
    }
    
    /**
     * Get provider name
     * 
     * @return provider name or null if not set
     */
    public String getProviderName() {
        return providerName;
    }
    
    /**
     * Get notification channel
     * 
     * @return notification channel or null if not set
     */
    public String getChannel() {
        return channel;
    }
    
    /**
     * Get formatted error message with provider context
     * 
     * @return formatted error message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (providerName != null || channel != null) {
            sb.append("[");
            if (providerName != null) {
                sb.append("Provider: ").append(providerName);
            }
            if (channel != null) {
                if (providerName != null) {
                    sb.append(", ");
                }
                sb.append("Channel: ").append(channel);
            }
            sb.append("] ");
        }
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return "ProviderValidationException{" +
               "message='" + getMessage() + '\'' +
               ", providerName='" + providerName + '\'' +
               ", channel='" + channel + '\'' +
               '}';
    }
}