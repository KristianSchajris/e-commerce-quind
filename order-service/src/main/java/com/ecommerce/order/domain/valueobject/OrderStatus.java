package com.ecommerce.order.domain.valueobject;

import java.util.Set;

/**
 * Order Status Value Object
 * 
 * Enumeration representing the possible states of an order in the system.
 * Implements state machine validation for valid transitions.
 * 
 * Design Patterns Applied:
 * - State Pattern: Encapsulates state-specific behavior
 * - Value Object Pattern: Immutable state representation
 * 
 * State Machine:
 * PENDING -> CONFIRMED -> PAYMENT_PROCESSING -> PAID -> SHIPPED -> DELIVERED
 *    |         |              |                 |
 *    v         v              v                 v
 * CANCELLED  CANCELLED     FAILED           CANCELLED
 */
public enum OrderStatus {
    
    /**
     * Order has been created but not yet validated
     */
    PENDING("Order created, awaiting validation"),
    
    /**
     * Order has been validated and inventory reserved
     */
    CONFIRMED("Order confirmed, inventory reserved"),
    
    /**
     * Payment is being processed
     */
    PAYMENT_PROCESSING("Payment processing in progress"),
    
    /**
     * Payment has been completed successfully
     */
    PAID("Payment completed successfully"),
    
    /**
     * Order has been shipped to customer
     */
    SHIPPED("Order shipped to customer"),
    
    /**
     * Order has been delivered to customer
     */
    DELIVERED("Order delivered to customer"),
    
    /**
     * Order has been cancelled
     */
    CANCELLED("Order cancelled"),
    
    /**
     * Order processing failed due to unrecoverable error
     */
    FAILED("Order processing failed");
    
    private final String description;
    
    OrderStatus(String description) {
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
     * Check if order can be cancelled from current status
     * 
     * @return true if cancellation is allowed
     */
    public boolean canBeCancelled() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * Check if order is in a final state (cannot be changed)
     * 
     * @return true if status is final
     */
    public boolean isFinal() {
        return this == DELIVERED || this == CANCELLED || this == FAILED;
    }
    
    /**
     * Check if order is in progress (not final, not initial)
     * 
     * @return true if order is being processed
     */
    public boolean isInProgress() {
        return this == CONFIRMED || this == PAYMENT_PROCESSING || this == PAID || this == SHIPPED;
    }
    
    /**
     * Check if payment can be processed from current status
     * 
     * @return true if payment processing is allowed
     */
    public boolean canProcessPayment() {
        return this == CONFIRMED;
    }
    
    /**
     * Check if order can be shipped from current status
     * 
     * @return true if shipping is allowed
     */
    public boolean canBeShipped() {
        return this == PAID;
    }
    
    /**
     * Check if order can be delivered from current status
     * 
     * @return true if delivery is allowed
     */
    public boolean canBeDelivered() {
        return this == SHIPPED;
    }
    
    /**
     * Get valid next states from current status
     * 
     * @return set of valid next states
     */
    public Set<OrderStatus> getValidNextStates() {
        return switch (this) {
            case PENDING -> Set.of(CONFIRMED, CANCELLED, FAILED);
            case CONFIRMED -> Set.of(PAYMENT_PROCESSING, CANCELLED, FAILED);
            case PAYMENT_PROCESSING -> Set.of(PAID, FAILED);
            case PAID -> Set.of(SHIPPED, CANCELLED);
            case SHIPPED -> Set.of(DELIVERED);
            case DELIVERED, CANCELLED, FAILED -> Set.of(); // Final states
        };
    }
    
    /**
     * Validate if transition to new status is allowed
     * 
     * @param newStatus target status
     * @return true if transition is valid
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        return getValidNextStates().contains(newStatus);
    }
    
    /**
     * Validate transition and throw exception if invalid
     * 
     * @param newStatus target status
     * @throws IllegalStateException if transition is not valid
     */
    public void validateTransition(OrderStatus newStatus) {
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("Invalid state transition from %s to %s. Valid transitions: %s",
                    this, newStatus, getValidNextStates())
            );
        }
    }
}