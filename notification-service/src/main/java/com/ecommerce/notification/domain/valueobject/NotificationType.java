package com.ecommerce.notification.domain.valueobject;

/**
 * Notification Type Value Object
 * 
 * Enumeration representing the different types of notifications in the system.
 * Encapsulates notification type specific behavior and configuration.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable notification type representation
 * - Strategy Pattern: Different behavior per notification type
 */
public enum NotificationType {
    
    /**
     * Order confirmation notification
     */
    ORDER_CONFIRMED("Order Confirmed", "Your order has been confirmed and is being processed.", true, 1),
    
    /**
     * Payment processed notification
     */
    PAYMENT_PROCESSED("Payment Processed", "Your payment has been processed successfully.", true, 1),
    
    /**
     * Payment failed notification
     */
    PAYMENT_FAILED("Payment Failed", "Your payment could not be processed. Please try again.", true, 2),
    
    /**
     * Order shipped notification
     */
    ORDER_SHIPPED("Order Shipped", "Your order has been shipped and is on its way.", true, 1),
    
    /**
     * Order delivered notification
     */
    ORDER_DELIVERED("Order Delivered", "Your order has been delivered successfully.", true, 1),
    
    /**
     * Order cancelled notification
     */
    ORDER_CANCELLED("Order Cancelled", "Your order has been cancelled.", true, 1),
    
    /**
     * Order failed notification
     */
    ORDER_FAILED("Order Failed", "Your order could not be processed due to an error.", true, 2),
    
    /**
     * General promotional notification
     */
    PROMOTIONAL("Promotional", "Special offers and promotions.", false, 0),
    
    /**
     * System maintenance notification
     */
    SYSTEM_MAINTENANCE("System Maintenance", "System maintenance notification.", false, 1);
    
    private final String displayName;
    private final String defaultMessage;
    private final boolean isTransactional;
    private final int priority; // 0 = low, 1 = normal, 2 = high
    
    NotificationType(String displayName, String defaultMessage, boolean isTransactional, int priority) {
        this.displayName = displayName;
        this.defaultMessage = defaultMessage;
        this.isTransactional = isTransactional;
        this.priority = priority;
    }
    
    /**
     * Get display name for the notification type
     * 
     * @return human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get default message for the notification type
     * 
     * @return default message template
     */
    public String getDefaultMessage() {
        return defaultMessage;
    }
    
    /**
     * Check if notification type is transactional
     * Transactional notifications are related to user actions and have higher priority
     * 
     * @return true if transactional
     */
    public boolean isTransactional() {
        return isTransactional;
    }
    
    /**
     * Get priority level for the notification type
     * 
     * @return priority level (0 = low, 1 = normal, 2 = high)
     */
    public int getPriority() {
        return priority;
    }
    
    /**
     * Check if notification type is high priority
     * 
     * @return true if high priority
     */
    public boolean isHighPriority() {
        return priority >= 2;
    }
    
    /**
     * Check if notification type requires immediate delivery
     * 
     * @return true if immediate delivery is required
     */
    public boolean requiresImmediateDelivery() {
        return switch (this) {
            case PAYMENT_FAILED, ORDER_FAILED -> true;
            case ORDER_CONFIRMED, PAYMENT_PROCESSED -> true;
            default -> false;
        };
    }
    
    /**
     * Get maximum retry attempts for this notification type
     * 
     * @return maximum retry attempts
     */
    public int getMaxRetryAttempts() {
        return switch (this) {
            case PAYMENT_FAILED, ORDER_FAILED -> 5; // Critical notifications
            case ORDER_CONFIRMED, PAYMENT_PROCESSED, ORDER_SHIPPED, ORDER_DELIVERED -> 3; // Important notifications
            case ORDER_CANCELLED -> 2; // Moderate importance
            case PROMOTIONAL, SYSTEM_MAINTENANCE -> 1; // Low importance
        };
    }
    
    /**
     * Get delivery channels for this notification type
     * 
     * @return array of delivery channels
     */
    public String[] getDeliveryChannels() {
        return switch (this) {
            case PAYMENT_FAILED, ORDER_FAILED -> new String[]{"EMAIL", "SMS", "PUSH"};
            case ORDER_CONFIRMED, PAYMENT_PROCESSED -> new String[]{"EMAIL", "PUSH"};
            case ORDER_SHIPPED, ORDER_DELIVERED -> new String[]{"EMAIL", "SMS"};
            case ORDER_CANCELLED -> new String[]{"EMAIL"};
            case PROMOTIONAL -> new String[]{"EMAIL", "PUSH"};
            case SYSTEM_MAINTENANCE -> new String[]{"EMAIL"};
        };
    }
    
    /**
     * Check if notification type supports specific delivery channel
     * 
     * @param channel delivery channel to check
     * @return true if channel is supported
     */
    public boolean supportsChannel(String channel) {
        String[] channels = getDeliveryChannels();
        for (String supportedChannel : channels) {
            if (supportedChannel.equalsIgnoreCase(channel)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get template name for this notification type
     * 
     * @return template name
     */
    public String getTemplateName() {
        return name().toLowerCase().replace("_", "-");
    }
    
    /**
     * Create NotificationType from string
     * 
     * @param type notification type string
     * @return NotificationType enum
     * @throws IllegalArgumentException if type is not supported
     */
    public static NotificationType fromString(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Notification type cannot be null");
        }
        
        try {
            return NotificationType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported notification type: " + type);
        }
    }
}