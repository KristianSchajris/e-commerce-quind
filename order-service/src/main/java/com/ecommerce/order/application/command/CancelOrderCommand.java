package com.ecommerce.order.application.command;

import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.Objects;

/**
 * Cancel Order Command
 * 
 * Command for cancelling an existing order.
 * Part of CQRS pattern implementation.
 * 
 * Design Patterns Applied:
 * - Command Pattern: Encapsulates order cancellation request
 * - Value Object Pattern: Immutable command with validation
 * 
 * CQRS:
 * - Write side command for order cancellation
 * - Contains all necessary data for order cancellation
 */
public record CancelOrderCommand(
    OrderId orderId,
    String reason,
    String cancelledBy,
    String correlationId
) {
    
    /**
     * Constructor with validation
     */
    public CancelOrderCommand {
        Objects.requireNonNull(orderId, "Order ID cannot be null");
        Objects.requireNonNull(reason, "Cancellation reason cannot be null");
        Objects.requireNonNull(cancelledBy, "Cancelled by cannot be null");
        Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        
        if (reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancellation reason cannot be empty");
        }
        
        if (cancelledBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancelled by cannot be empty");
        }
        
        if (correlationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Correlation ID cannot be empty");
        }
    }
    
    /**
     * Factory method for creating command
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param cancelledBy who cancelled the order
     * @param correlationId correlation ID
     * @return CancelOrderCommand instance
     */
    public static CancelOrderCommand of(OrderId orderId, String reason, String cancelledBy, String correlationId) {
        return new CancelOrderCommand(orderId, reason, cancelledBy, correlationId);
    }
    
    /**
     * Factory method for customer cancellation
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param correlationId correlation ID
     * @return CancelOrderCommand instance
     */
    public static CancelOrderCommand byCustomer(OrderId orderId, String reason, String correlationId) {
        return new CancelOrderCommand(orderId, reason, "CUSTOMER", correlationId);
    }
    
    /**
     * Factory method for system cancellation
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param correlationId correlation ID
     * @return CancelOrderCommand instance
     */
    public static CancelOrderCommand bySystem(OrderId orderId, String reason, String correlationId) {
        return new CancelOrderCommand(orderId, reason, "SYSTEM", correlationId);
    }
    
    /**
     * Check if cancellation is by customer
     * 
     * @return true if cancelled by customer
     */
    public boolean isCancelledByCustomer() {
        return "CUSTOMER".equalsIgnoreCase(cancelledBy);
    }
    
    /**
     * Check if cancellation is by system
     * 
     * @return true if cancelled by system
     */
    public boolean isCancelledBySystem() {
        return "SYSTEM".equalsIgnoreCase(cancelledBy);
    }
}