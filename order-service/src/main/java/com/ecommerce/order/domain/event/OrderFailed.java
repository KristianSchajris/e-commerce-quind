package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.Objects;

/**
 * Order Failed Domain Event
 * 
 * Event published when an order processing has failed due to unrecoverable error.
 * Indicates that the order cannot be completed and requires manual intervention.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers failure handling workflow
 * - Initiates customer notification about failure
 * - Enables error tracking and monitoring
 */
public class OrderFailed extends DomainEvent {
    
    private final OrderId orderId;
    private final String failureReason;
    private final String errorCode;
    private final String failureStage;
    
    /**
     * Constructor for OrderFailed event
     * 
     * @param orderId unique order identifier
     * @param failureReason detailed failure reason
     * @param errorCode error code for categorization
     * @param failureStage stage where failure occurred
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public OrderFailed(
            OrderId orderId,
            String failureReason,
            String errorCode,
            String failureStage,
            String correlationId,
            String causationId,
            int version) {
        super(orderId.toString(), correlationId, "system", Long.valueOf(version));
        
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.failureReason = Objects.requireNonNull(failureReason, "Failure reason cannot be null");
        this.errorCode = Objects.requireNonNull(errorCode, "Error code cannot be null");
        this.failureStage = Objects.requireNonNull(failureStage, "Failure stage cannot be null");
        
        if (failureReason.trim().isEmpty()) {
            throw new IllegalArgumentException("Failure reason cannot be empty");
        }
        
        if (errorCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Error code cannot be empty");
        }
        
        if (failureStage.trim().isEmpty()) {
            throw new IllegalArgumentException("Failure stage cannot be empty");
        }
    }
    
    /**
     * Factory method for creating OrderFailed event
     * 
     * @param orderId order identifier
     * @param failureReason failure reason
     * @param errorCode error code
     * @param failureStage failure stage
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderFailed event
     */
    public static OrderFailed of(
            OrderId orderId,
            String failureReason,
            String errorCode,
            String failureStage,
            String correlationId,
            String causationId) {
        return new OrderFailed(orderId, failureReason, errorCode, failureStage, correlationId, causationId, 1);
    }
    
    /**
     * Factory method for validation failure
     * 
     * @param orderId order identifier
     * @param failureReason failure reason
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderFailed event
     */
    public static OrderFailed validationFailure(
            OrderId orderId,
            String failureReason,
            String correlationId,
            String causationId) {
        return new OrderFailed(orderId, failureReason, "VALIDATION_ERROR", "VALIDATION", correlationId, causationId, 1);
    }
    
    /**
     * Factory method for inventory failure
     * 
     * @param orderId order identifier
     * @param failureReason failure reason
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderFailed event
     */
    public static OrderFailed inventoryFailure(
            OrderId orderId,
            String failureReason,
            String correlationId,
            String causationId) {
        return new OrderFailed(orderId, failureReason, "INVENTORY_ERROR", "INVENTORY_CHECK", correlationId, causationId, 1);
    }
    
    /**
     * Factory method for payment failure
     * 
     * @param orderId order identifier
     * @param failureReason failure reason
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderFailed event
     */
    public static OrderFailed paymentFailure(
            OrderId orderId,
            String failureReason,
            String correlationId,
            String causationId) {
        return new OrderFailed(orderId, failureReason, "PAYMENT_ERROR", "PAYMENT_PROCESSING", correlationId, causationId, 1);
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
     * Get failure reason
     * 
     * @return detailed failure reason
     */
    public String getFailureReason() {
        return failureReason;
    }
    
    /**
     * Get error code
     * 
     * @return error code for categorization
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get failure stage
     * 
     * @return stage where failure occurred
     */
    public String getFailureStage() {
        return failureStage;
    }
    
    /**
     * Check if failure is recoverable
     * 
     * @return true if failure might be recoverable
     */
    public boolean isRecoverable() {
        return switch (errorCode) {
            case "NETWORK_ERROR", "TIMEOUT_ERROR", "SERVICE_UNAVAILABLE" -> true;
            case "VALIDATION_ERROR", "INVENTORY_ERROR", "PAYMENT_DECLINED" -> false;
            default -> false;
        };
    }
    
    /**
     * Check if failure requires customer notification
     * 
     * @return true if customer should be notified
     */
    public boolean requiresCustomerNotification() {
        return switch (errorCode) {
            case "PAYMENT_DECLINED", "INVENTORY_ERROR", "VALIDATION_ERROR" -> true;
            case "NETWORK_ERROR", "TIMEOUT_ERROR" -> false;
            default -> true;
        };
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("OrderFailed{orderId=%s, errorCode='%s', failureStage='%s', reason='%s', correlationId='%s'}",
            orderId, errorCode, failureStage, failureReason, getCorrelationId());
    }
}