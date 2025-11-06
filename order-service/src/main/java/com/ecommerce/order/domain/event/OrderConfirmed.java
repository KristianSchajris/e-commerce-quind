package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.valueobject.Money;
import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.Objects;

/**
 * Order Confirmed Domain Event
 * 
 * Event published when an order has been validated and confirmed.
 * Indicates that inventory has been reserved and payment processing can begin.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers payment processing workflow
 * - Indicates inventory reservation success
 * - Enables downstream service coordination
 */
public class OrderConfirmed extends DomainEvent {
    
    private final OrderId orderId;
    private final Money totalAmount;
    private final String paymentMethod;
    
    /**
     * Constructor for OrderConfirmed event
     * 
     * @param orderId unique order identifier
     * @param totalAmount confirmed order amount
     * @param paymentMethod payment method for processing
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public OrderConfirmed(
            OrderId orderId,
            Money totalAmount,
            String paymentMethod,
            String correlationId,
            String causationId,
            int version) {
        super(orderId.toString(), correlationId, "system", Long.valueOf(version));
        
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.totalAmount = Objects.requireNonNull(totalAmount, "Total amount cannot be null");
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        
        if (!totalAmount.isPositive()) {
            throw new IllegalArgumentException("Total amount must be positive");
        }
        
        if (paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
    }
    
    /**
     * Factory method for creating OrderConfirmed event
     * 
     * @param orderId order identifier
     * @param totalAmount confirmed amount
     * @param paymentMethod payment method
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return OrderConfirmed event
     */
    public static OrderConfirmed of(
            OrderId orderId,
            Money totalAmount,
            String paymentMethod,
            String correlationId,
            String causationId) {
        return new OrderConfirmed(orderId, totalAmount, paymentMethod, correlationId, causationId, 1);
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
     * Get confirmed total amount
     * 
     * @return total amount
     */
    public Money getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Get payment method for processing
     * 
     * @return payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Check if payment method is credit card
     * 
     * @return true if credit card payment
     */
    public boolean isCreditCardPayment() {
        return "CREDIT_CARD".equalsIgnoreCase(paymentMethod);
    }
    
    /**
     * Check if payment method is digital wallet
     * 
     * @return true if digital wallet payment
     */
    public boolean isDigitalWalletPayment() {
        return "DIGITAL_WALLET".equalsIgnoreCase(paymentMethod);
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("OrderConfirmed{orderId=%s, totalAmount=%s, paymentMethod='%s', correlationId='%s'}",
            orderId, totalAmount, paymentMethod, getCorrelationId());
    }
}