package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.Objects;

/**
 * Order Cancelled Domain Event
 * 
 * Event published when an order has been cancelled by customer or system.
 * Indicates that any reserved resources should be released.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers inventory release workflow
 * - Initiates refund processing if payment was made
 * - Enables cleanup of reserved resources
 */
public class OrderCancelled extends DomainEvent {
    
    private final OrderId orderId;
    private final String reason;
    private final String cancelledBy;
    
    /**
     * Constructor for OrderCancelled event
     * 
     * @param orderId unique order identifier
     * @param reason cancellation reason
     * @param cancelledBy who cancelled the order (CUSTOMER, SYSTEM, ADMIN)
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public OrderCancelled(
            OrderId orderId,
            String reason,
            String cancelledBy,
            String correlationId,
            String causationId,
            int version) {
        super(orderId.toString(), correlationId, cancelledBy, Long.valueOf(version));
        
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.reason = Objects.requireNonNull(reason, "Cancellation reason cannot be null");
        this.cancelledBy = Objects.requireNonNull(cancelledBy, "Cancelled by cannot be null");
        
        if (reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancellation reason cannot be empty");
        }
        
        if (cancelledBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancelled by cannot be empty");
        }
    }
    
    /**
     * Factory method for creating OrderCancelled event
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param cancelledBy who cancelled the order
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderCancelled event
     */
    public static OrderCancelled of(
            OrderId orderId,
            String reason,
            String cancelledBy,
            String correlationId,
            String causationId) {
        return new OrderCancelled(orderId, reason, cancelledBy, correlationId, causationId, 1);
    }
    
    /**
     * Factory method for customer cancellation
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderCancelled event
     */
    public static OrderCancelled byCustomer(
            OrderId orderId,
            String reason,
            String correlationId,
            String causationId) {
        return new OrderCancelled(orderId, reason, "CUSTOMER", correlationId, causationId, 1);
    }
    
    /**
     * Factory method for system cancellation
     * 
     * @param orderId order identifier
     * @param reason cancellation reason
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderCancelled event
     */
    public static OrderCancelled bySystem(
            OrderId orderId,
            String reason,
            String correlationId,
            String causationId) {
        return new OrderCancelled(orderId, reason, "SYSTEM", correlationId, causationId, 1);
    }
    
    @Override
    public String getAggregateId() {
        return orderId.toString();
    }
    
    // Removed getAggregateType() as it's not part of the base DomainEvent interface
    
    /**
     * Get order identifier
     * 
     * @return order ID
     */
    public OrderId getOrderId() {
        return orderId;
    }
    
    /**
     * Get cancellation reason
     * 
     * @return reason for cancellation
     */
    public String getReason() {
        return reason;
    }
    
    /**
     * Get who cancelled the order
     * 
     * @return cancelled by (CUSTOMER, SYSTEM, ADMIN)
     */
    public String getCancelledBy() {
        return cancelledBy;
    }
    
    /**
     * Check if order was cancelled by customer
     * 
     * @return true if cancelled by customer
     */
    public boolean isCancelledByCustomer() {
        return "CUSTOMER".equalsIgnoreCase(cancelledBy);
    }
    
    /**
     * Check if order was cancelled by system
     * 
     * @return true if cancelled by system
     */
    public boolean isCancelledBySystem() {
        return "SYSTEM".equalsIgnoreCase(cancelledBy);
    }
    
    /**
     * Check if order was cancelled by admin
     * 
     * @return true if cancelled by admin
     */
    public boolean isCancelledByAdmin() {
        return "ADMIN".equalsIgnoreCase(cancelledBy);
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("OrderCancelled{orderId=%s, reason='%s', cancelledBy='%s', correlationId='%s'}",
            orderId, reason, cancelledBy, getCorrelationId());
    }
}