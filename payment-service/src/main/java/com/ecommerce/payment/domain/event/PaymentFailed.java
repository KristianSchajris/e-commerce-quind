package com.ecommerce.payment.domain.event;

import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.OrderId;
import com.ecommerce.payment.domain.valueobject.PaymentId;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;

import java.util.Objects;

/**
 * Payment Failed Domain Event
 * 
 * Event published when a payment processing has failed.
 * Indicates that payment could not be completed and order should be handled accordingly.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with essential payload
 * 
 * Business Significance:
 * - Triggers order failure handling workflow
 * - Initiates customer notification about payment failure
 * - Enables error tracking and retry logic
 */
public class PaymentFailed extends DomainEvent {
    
    private final PaymentId paymentId;
    private final OrderId orderId;
    private final Money amount;
    private final PaymentMethod paymentMethod;
    private final String errorCode;
    private final String errorMessage;
    private final int attemptNumber;
    private final boolean canRetry;
    
    /**
     * Constructor for PaymentFailed event
     * 
     * @param paymentId unique payment identifier
     * @param orderId order identifier
     * @param amount attempted amount
     * @param paymentMethod payment method used
     * @param errorCode error code from payment gateway
     * @param errorMessage detailed error message
     * @param attemptNumber attempt number that failed
     * @param canRetry whether payment can be retried
     * @param correlationId correlation ID for tracing
     * @param causationId causation ID from previous event
     * @param version event version
     */
    public PaymentFailed(
            PaymentId paymentId,
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            String errorCode,
            String errorMessage,
            int attemptNumber,
            boolean canRetry,
            String correlationId,
            String causationId,
            Long version) {
        super(paymentId.toString(), correlationId, causationId, version);
        
        this.paymentId = Objects.requireNonNull(paymentId, "Payment ID cannot be null");
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        this.errorCode = Objects.requireNonNull(errorCode, "Error code cannot be null");
        this.errorMessage = Objects.requireNonNull(errorMessage, "Error message cannot be null");
        this.attemptNumber = validateAttemptNumber(attemptNumber);
        this.canRetry = canRetry;
        
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        
        if (errorCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Error code cannot be empty");
        }
        
        if (errorMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("Error message cannot be empty");
        }
    }
    
    /**
     * Factory method for creating PaymentFailed event
     * 
     * @param paymentId payment identifier
     * @param orderId order identifier
     * @param amount attempted amount
     * @param paymentMethod payment method
     * @param errorCode error code
     * @param errorMessage error message
     * @param attemptNumber attempt number
     * @param canRetry whether retry is possible
     * @param correlationId correlation ID
     * @param causationId causation ID
     * @return PaymentFailed event
     */
    public static PaymentFailed of(
            PaymentId paymentId,
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            String errorCode,
            String errorMessage,
            int attemptNumber,
            boolean canRetry,
            String correlationId,
            String causationId) {
        return new PaymentFailed(paymentId, orderId, amount, paymentMethod, 
            errorCode, errorMessage, attemptNumber, canRetry, correlationId, causationId, 1L);
    }
    
    // Métodos de acceso para compatibilidad con el event handler
    public String paymentId() {
        return paymentId.toString();
    }
    
    public String orderId() {
        return orderId.toString();
    }
    
    public String errorCode() {
        return errorCode;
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
     * Get attempted amount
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
     * Get error code
     * 
     * @return error code from payment gateway
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get error message
     * 
     * @return detailed error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Get attempt number that failed
     * 
     * @return attempt number
     */
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    /**
     * Check if payment can be retried
     * 
     * @return true if retry is possible
     */
    public boolean canRetry() {
        return canRetry;
    }
    
    /**
     * Check if this was the first attempt
     * 
     * @return true if first attempt
     */
    public boolean isFirstAttempt() {
        return attemptNumber == 1;
    }
    
    /**
     * Check if failure is due to insufficient funds
     * 
     * @return true if insufficient funds error
     */
    public boolean isInsufficientFunds() {
        return "INSUFFICIENT_FUNDS".equals(errorCode);
    }
    
    /**
     * Check if failure is due to invalid card
     * 
     * @return true if invalid card error
     */
    public boolean isInvalidCard() {
        return "INVALID_CARD".equals(errorCode) || "CARD_DECLINED".equals(errorCode);
    }
    
    /**
     * Check if failure is due to network/gateway issues
     * 
     * @return true if network/gateway error
     */
    public boolean isNetworkError() {
        return "NETWORK_ERROR".equals(errorCode) || "GATEWAY_TIMEOUT".equals(errorCode);
    }
    
    /**
     * Validate attempt number
     * 
     * @param attemptNumber attempt number to validate
     * @return validated attempt number
     */
    private int validateAttemptNumber(int attemptNumber) {
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("Attempt number must be positive: " + attemptNumber);
        }
        return attemptNumber;
    }
    
    /**
     * String representation of the event
     */
    @Override
    public String toString() {
        return String.format("PaymentFailed{paymentId=%s, orderId=%s, errorCode='%s', attemptNumber=%d, canRetry=%s, correlationId='%s'}",
            paymentId, orderId, errorCode, attemptNumber, canRetry, getCorrelationId());
    }
}