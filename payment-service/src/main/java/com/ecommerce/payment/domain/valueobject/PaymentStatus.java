package com.ecommerce.payment.domain.valueobject;

/**
 * Payment Status Value Object
 * 
 * Simple enumeration representing the possible states of a payment in the system.
 * State transitions are managed by the Order Service state machine.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable state representation
 * 
 * Status Flow (managed by Order Service):
 * PENDING -> PROCESSING -> COMPLETED
 *    |           |
 *    v           v
 * FAILED      FAILED
 */
public enum PaymentStatus {
    
    /**
     * Payment has been initiated but not yet processed
     */
    PENDING("Payment initiated, awaiting processing"),
    
    /**
     * Payment is being processed by payment gateway
     */
    PROCESSING("Payment processing in progress"),
    
    /**
     * Payment has been completed successfully
     */
    COMPLETED("Payment completed successfully"),
    
    /**
     * Payment processing failed
     */
    FAILED("Payment processing failed");
    
    private final String description;
    
    PaymentStatus(String description) {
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
     * Check if payment is in a final state (cannot be changed)
     * 
     * @return true if status is final
     */
    public boolean isFinal() {
        return this == COMPLETED || this == FAILED;
    }
    
    /**
     * Check if payment is in progress (not final, not initial)
     * 
     * @return true if payment is being processed
     */
    public boolean isInProgress() {
        return this == PROCESSING;
    }
    
    /**
     * Check if payment was successful
     * 
     * @return true if payment completed successfully
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }
    
    /**
     * Check if payment has failed
     * 
     * @return true if payment failed
     */
    public boolean hasFailed() {
        return this == FAILED;
    }
}