package com.ecommerce.notification.domain.valueobject;

/**
 * Delivery Status Value Object
 * 
 * Simple enumeration representing the possible delivery states of a notification.
 * State transitions are managed by the Order Service state machine.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable state representation
 * 
 * Status Flow (managed by Order Service):
 * PENDING -> SENT -> DELIVERED
 *    |        |
 *    v        v
 * FAILED   FAILED
 */
public enum DeliveryStatus {
    
    /**
     * Notification is pending delivery
     */
    PENDING("Notification is pending delivery"),
    
    /**
     * Notification has been sent to delivery channel
     */
    SENT("Notification sent to delivery channel"),
    
    /**
     * Notification has been delivered successfully
     */
    DELIVERED("Notification delivered successfully"),
    
    /**
     * Notification delivery failed
     */
    FAILED("Notification delivery failed");
    
    private final String description;
    
    DeliveryStatus(String description) {
        this.description = description;
    }
    
    /**
     * Get human-readable description of the status
     * 
     * @return status description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if delivery status is final (cannot be changed)
     * 
     * @return true if status is final
     */
    public boolean isFinal() {
        return this == DELIVERED || this == FAILED;
    }
    
    /**
     * Check if delivery is in progress (not final, not initial)
     * 
     * @return true if delivery is in progress
     */
    public boolean isInProgress() {
        return this == SENT;
    }
    
    /**
     * Check if delivery is successful
     * 
     * @return true if delivered successfully
     */
    public boolean isSuccessful() {
        return this == DELIVERED;
    }
    
    /**
     * Check if delivery has failed
     * 
     * @return true if delivery failed
     */
    public boolean hasFailed() {
        return this == FAILED;
    }
}