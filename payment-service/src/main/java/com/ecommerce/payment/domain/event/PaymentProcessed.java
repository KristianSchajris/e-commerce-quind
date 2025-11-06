package com.ecommerce.payment.domain.event;

import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.OrderId;
import com.ecommerce.payment.domain.valueobject.PaymentId;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;

import java.util.Objects;

/**
 * Payment Processed Domain Event
 * 
 * Event published when a payment has been successfully processed.
 * Indicates that payment is complete and order can proceed.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers order confirmation workflow
 * - Indicates successful payment completion
 * - Enables downstream service coordination
 */
public class PaymentProcessed extends DomainEvent {
    
    private final PaymentId paymentId;
    private final OrderId orderId;
    private final Money amount;
    private final PaymentMethod paymentMethod;
    private final String gatewayTransactionId;
    
    /**
     * Constructor for PaymentProcessed event
     * 
     * @param paymentId unique payment identifier
     * @param orderId order identifier
     * @param amount processed amount
     * @param paymentMethod payment method used
     * @param gatewayTransactionId transaction ID from payment gateway
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public PaymentProcessed(
            PaymentId paymentId,
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            String gatewayTransactionId,
            String correlationId,
            String causationId,
            Long version) {
        super(paymentId.toString(), correlationId, causationId, version);
        
        this.paymentId = Objects.requireNonNull(paymentId, "Payment ID cannot be null");
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        this.gatewayTransactionId = Objects.requireNonNull(gatewayTransactionId, "Gateway transaction ID cannot be null");
        
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        
        if (gatewayTransactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Gateway transaction ID cannot be empty");
        }
    }
    
    /**
     * Factory method for creating PaymentProcessed event
     * 
     * @param paymentId payment identifier
     * @param orderId order identifier
     * @param amount processed amount
     * @param paymentMethod payment method
     * @param gatewayTransactionId gateway transaction ID
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return PaymentProcessed event
     */
    public static PaymentProcessed of(
            PaymentId paymentId,
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            String gatewayTransactionId,
            String correlationId,
            String causationId) {
        return new PaymentProcessed(paymentId, orderId, amount, paymentMethod, 
            gatewayTransactionId, correlationId, causationId, 1L);
    }
    
    // Métodos de acceso para compatibilidad con el event handler
    public String paymentId() {
        return paymentId.toString();
    }
    
    public String orderId() {
        return orderId.toString();
    }
    
    /**
     * Get payment identifier
     * 
     * @return payment ID
     */
    public PaymentId getPaymentId() {
        return paymentId;
    }
    
    /**
     * Get order identifier
     * 
     * @return order ID
     */
    public OrderId getOrderId() {
        return orderId;
    }
    
    /**
     * Get processed amount
     * 
     * @return payment amount
     */
    public Money getAmount() {
        return amount;
    }
    
    /**
     * Get payment method used
     * 
     * @return payment method
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Get gateway transaction ID
     * 
     * @return transaction ID from payment gateway
     */
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }
    
    /**
     * Check if payment was processed with credit card
     * 
     * @return true if credit card payment
     */
    public boolean isCreditCardPayment() {
        return paymentMethod == PaymentMethod.CREDIT_CARD;
    }
    
    /**
     * Check if payment was processed with digital wallet
     * 
     * @return true if digital wallet payment
     */
    public boolean isDigitalWalletPayment() {
        return paymentMethod == PaymentMethod.DIGITAL_WALLET;
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("PaymentProcessed{paymentId=%s, orderId=%s, amount=%s, paymentMethod=%s, correlationId='%s'}",
            paymentId, orderId, amount, paymentMethod, getCorrelationId());
    }
}