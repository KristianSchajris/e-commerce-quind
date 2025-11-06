package com.ecommerce.payment.domain.aggregate;

import com.ecommerce.payment.domain.entity.PaymentAttempt;
import com.ecommerce.payment.domain.event.DomainEvent;
import com.ecommerce.payment.domain.event.PaymentFailed;
import com.ecommerce.payment.domain.event.PaymentProcessed;
import com.ecommerce.payment.domain.valueobject.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Payment Aggregate Root
 * 
 * Main aggregate for payment processing domain.
 * Implements business rules, state machine, and event generation.
 * 
 * Design Patterns Applied:
 * - Aggregate Pattern: Consistency boundary for payment operations
 * - State Machine Pattern: Manages payment status transitions
 * - Domain Event Pattern: Publishes events for state changes
 * - Factory Pattern: Static factory methods for creation
 * 
 * Business Rules:
 * - Payment must have positive amount
 * - Status transitions must follow state machine rules
 * - Events are generated for all significant state changes
 * - Retry logic with configurable limits
 */
public class Payment {
    
    private final PaymentId paymentId;
    private final OrderId orderId;
    private final Money amount;
    private final PaymentMethod paymentMethod;
    private final Instant createdAt;
    private PaymentStatus status;
    private Instant lastModifiedAt;
    private final List<PaymentAttempt> attempts;
    private final List<DomainEvent> domainEvents;
    private int version;
    
    /**
     * Private constructor for Payment aggregate
     * Use factory methods for creation
     */
    private Payment(
            PaymentId paymentId,
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            Instant createdAt) {
        
        this.paymentId = Objects.requireNonNull(paymentId, "Payment ID cannot be null");
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.status = PaymentStatus.PENDING;
        this.lastModifiedAt = createdAt;
        this.attempts = new ArrayList<>();
        this.domainEvents = new ArrayList<>();
        this.version = 1;
        
        validateBusinessRules();
    }
    
    /**
     * Factory method to create new payment
     * 
     * @param orderId order identifier
     * @param amount payment amount
     * @param paymentMethod payment method
     * @param correlationId correlation ID for tracing
     * @return new Payment instance
     */
    public static Payment create(
            OrderId orderId,
            Money amount,
            PaymentMethod paymentMethod,
            String correlationId) {
        
        PaymentId paymentId = PaymentId.generate();
        Instant now = Instant.now();
        
        Payment payment = new Payment(paymentId, orderId, amount, paymentMethod, now);
        
        // Create first payment attempt
        PaymentAttempt firstAttempt = PaymentAttempt.create(paymentId, 1);
        payment.attempts.add(firstAttempt);
        
        return payment;
    }
    
    /**
     * Process the payment
     * 
     * @param gatewayTransactionId transaction ID from payment gateway
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @return true if processing started successfully
     */
    public boolean processPayment(String gatewayTransactionId, String correlationId, String causationId) {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Payment %s cannot be processed from status %s", paymentId, status)
            );
        }
        
        PaymentAttempt currentAttempt = getCurrentAttempt();
        currentAttempt.startProcessing(gatewayTransactionId);
        
        this.status = PaymentStatus.PROCESSING;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        return true;
    }
    
    /**
     * Complete the payment successfully
     * 
     * @param gatewayTransactionId final transaction ID from payment gateway
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     */
    public void completePayment(String gatewayTransactionId, String correlationId, String causationId) {
        if (status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                String.format("Payment %s cannot be completed from status %s", paymentId, status)
            );
        }
        
        PaymentAttempt currentAttempt = getCurrentAttempt();
        currentAttempt.markAsCompleted(gatewayTransactionId);
        
        this.status = PaymentStatus.COMPLETED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Generate PaymentProcessed event
        PaymentProcessed event = PaymentProcessed.of(
            this.paymentId,
            this.orderId,
            this.amount,
            this.paymentMethod,
            gatewayTransactionId,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Fail the payment
     * 
     * @param errorCode error code from payment gateway
     * @param errorMessage detailed error message
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     */
    public void failPayment(String errorCode, String errorMessage, String correlationId, String causationId) {
        if (status.isFinal()) {
            throw new IllegalStateException(
                String.format("Payment %s cannot fail from final status %s", paymentId, status)
            );
        }
        
        PaymentAttempt currentAttempt = getCurrentAttempt();
        currentAttempt.markAsFailed(errorCode, errorMessage);
        
        boolean canRetry = canRetryPayment();
        
        if (!canRetry) {
            this.status = PaymentStatus.FAILED;
            this.lastModifiedAt = Instant.now();
            this.version++;
        } else {
            // Reset to PENDING for retry
            this.status = PaymentStatus.PENDING;
            this.lastModifiedAt = Instant.now();
            this.version++;
        }
        
        // Generate PaymentFailed event
        PaymentFailed event = PaymentFailed.of(
            this.paymentId,
            this.orderId,
            this.amount,
            this.paymentMethod,
            errorCode,
            errorMessage,
            currentAttempt.getAttemptNumber(),
            canRetry,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Retry payment processing
     * 
     * @param correlationId correlation ID
     * @return true if retry was initiated
     */
    public boolean retryPayment(String correlationId) {
        if (!canRetryPayment()) {
            return false;
        }
        
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Payment %s cannot be retried from status %s", paymentId, status)
            );
        }
        
        int nextAttemptNumber = attempts.size() + 1;
        PaymentAttempt retryAttempt = PaymentAttempt.create(paymentId, nextAttemptNumber);
        attempts.add(retryAttempt);
        
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        return true;
    }
    
    /**
     * Check if payment can be retried
     * 
     * @return true if retry is possible
     */
    public boolean canRetryPayment() {
        if (status.isFinal() && status == PaymentStatus.COMPLETED) {
            return false; // Cannot retry successful payments
        }
        
        int maxRetries = paymentMethod.getMaxRetryAttempts();
        return attempts.size() < maxRetries;
    }
    
    /**
     * Get current payment attempt
     * 
     * @return current payment attempt
     */
    public PaymentAttempt getCurrentAttempt() {
        if (attempts.isEmpty()) {
            throw new IllegalStateException("Payment has no attempts");
        }
        return attempts.get(attempts.size() - 1);
    }
    
    /**
     * Get total number of attempts
     * 
     * @return number of attempts
     */
    public int getAttemptCount() {
        return attempts.size();
    }
    
    /**
     * Check if payment is successful
     * 
     * @return true if payment completed successfully
     */
    public boolean isSuccessful() {
        return status == PaymentStatus.COMPLETED;
    }
    
    /**
     * Check if payment has failed permanently
     * 
     * @return true if payment failed and cannot be retried
     */
    public boolean hasFailed() {
        return status == PaymentStatus.FAILED;
    }
    
    /**
     * Check if payment is still being processed
     * 
     * @return true if payment is in progress
     */
    public boolean isInProgress() {
        return status.isInProgress();
    }
    
    /**
     * Get processing fee for this payment
     * 
     * @return processing fee amount
     */
    public Money getProcessingFee() {
        return amount.percentage(paymentMethod.getProcessingFeePercentage());
    }
    
    /**
     * Get net amount after processing fee
     * 
     * @return net amount
     */
    public Money getNetAmount() {
        return amount.subtract(getProcessingFee());
    }
    
    /**
     * Validate business rules
     * 
     * @throws IllegalArgumentException if business rules are violated
     */
    private void validateBusinessRules() {
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
    }
    
    /**
     * Add domain event to the aggregate
     * 
     * @param event domain event to add
     */
    private void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    // Getters
    
    public PaymentId getPaymentId() {
        return paymentId;
    }
    
    public OrderId getOrderId() {
        return orderId;
    }
    
    public Money getAmount() {
        return amount;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public PaymentStatus getStatus() {
        return status;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public Instant getLastModifiedAt() {
        return lastModifiedAt;
    }
    
    public List<PaymentAttempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }
    
    public int getVersion() {
        return version;
    }
    
    /**
     * Get and clear domain events
     * 
     * @return list of domain events
     */
    public List<DomainEvent> getDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }
    
    /**
     * Check if aggregate has uncommitted events
     * 
     * @return true if there are uncommitted events
     */
    public boolean hasUncommittedEvents() {
        return !domainEvents.isEmpty();
    }
    
    /**
     * Mark events as committed (clear them)
     */
    public void markEventsAsCommitted() {
        domainEvents.clear();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Payment payment = (Payment) obj;
        return Objects.equals(paymentId, payment.paymentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }
    
    @Override
    public String toString() {
        return String.format("Payment{paymentId=%s, orderId=%s, status=%s, amount=%s, attempts=%d}",
            paymentId, orderId, status, amount, attempts.size());
    }
}