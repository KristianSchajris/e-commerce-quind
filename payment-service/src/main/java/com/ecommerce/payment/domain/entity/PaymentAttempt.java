package com.ecommerce.payment.domain.entity;

import com.ecommerce.payment.domain.valueobject.PaymentId;
import com.ecommerce.payment.domain.valueobject.PaymentStatus;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Payment Attempt Entity
 * 
 * Entity representing an individual attempt to process a payment.
 * Contains attempt-specific information and status tracking.
 * 
 * Design Patterns Applied:
 * - Entity Pattern: Has identity and mutable state
 * - Value Object Pattern: Uses value objects for properties
 * - Factory Method Pattern: Static factory methods for creation
 * 
 * Business Rules:
 * - Each attempt has a unique identifier
 * - Attempts track status transitions
 * - Error information is captured for failed attempts
 */
public class PaymentAttempt {
    
    private final UUID attemptId;
    private final PaymentId paymentId;
    private PaymentStatus status;
    private final Instant attemptedAt;
    private Instant completedAt;
    private String errorCode;
    private String errorMessage;
    private String gatewayTransactionId;
    private final int attemptNumber;
    
    /**
     * Private constructor for PaymentAttempt
     * Use factory methods for creation
     * 
     * @param attemptId unique attempt identifier
     * @param paymentId payment identifier
     * @param attemptNumber attempt number (1-based)
     */
    private PaymentAttempt(UUID attemptId, PaymentId paymentId, int attemptNumber) {
        this.attemptId = Objects.requireNonNull(attemptId, "Attempt ID cannot be null");
        this.paymentId = Objects.requireNonNull(paymentId, "Payment ID cannot be null");
        this.attemptNumber = validateAttemptNumber(attemptNumber);
        this.status = PaymentStatus.PENDING;
        this.attemptedAt = Instant.now();
    }
    
    /**
     * Factory method to create new payment attempt
     * 
     * @param paymentId payment identifier
     * @param attemptNumber attempt number (1-based)
     * @return new PaymentAttempt instance
     */
    public static PaymentAttempt create(PaymentId paymentId, int attemptNumber) {
        return new PaymentAttempt(UUID.randomUUID(), paymentId, attemptNumber);
    }
    
    /**
     * Start processing the payment attempt
     * 
     * @param gatewayTransactionId transaction ID from payment gateway
     */
    public void startProcessing(String gatewayTransactionId) {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot start processing attempt %s in status %s", attemptId, status)
            );
        }
        
        this.status = PaymentStatus.PROCESSING;
        this.gatewayTransactionId = gatewayTransactionId;
    }
    
    /**
     * Mark attempt as completed successfully
     * 
     * @param gatewayTransactionId final transaction ID from payment gateway
     */
    public void markAsCompleted(String gatewayTransactionId) {
        if (status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                String.format("Cannot complete attempt %s in status %s", attemptId, status)
            );
        }
        
        this.status = PaymentStatus.COMPLETED;
        this.gatewayTransactionId = gatewayTransactionId;
        this.completedAt = Instant.now();
        this.errorCode = null;
        this.errorMessage = null;
    }
    
    /**
     * Mark attempt as failed
     * 
     * @param errorCode error code from payment gateway
     * @param errorMessage detailed error message
     */
    public void markAsFailed(String errorCode, String errorMessage) {
        if (status.isFinal()) {
            throw new IllegalStateException(
                String.format("Cannot fail attempt %s in final status %s", attemptId, status)
            );
        }
        
        this.status = PaymentStatus.FAILED;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }
    
    /**
     * Check if attempt was successful
     * 
     * @return true if attempt completed successfully
     */
    public boolean isSuccessful() {
        return status == PaymentStatus.COMPLETED;
    }
    
    /**
     * Check if attempt failed
     * 
     * @return true if attempt failed
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }
    
    /**
     * Check if attempt is still in progress
     * 
     * @return true if attempt is being processed
     */
    public boolean isInProgress() {
        return status.isInProgress();
    }
    
    /**
     * Get processing duration in milliseconds
     * 
     * @return processing duration, or null if not completed
     */
    public Long getProcessingDurationMs() {
        if (completedAt == null) {
            return null;
        }
        return completedAt.toEpochMilli() - attemptedAt.toEpochMilli();
    }
    
    /**
     * Check if this is the first attempt
     * 
     * @return true if attempt number is 1
     */
    public boolean isFirstAttempt() {
        return attemptNumber == 1;
    }
    
    /**
     * Check if this is a retry attempt
     * 
     * @return true if attempt number is greater than 1
     */
    public boolean isRetryAttempt() {
        return attemptNumber > 1;
    }
    
    /**
     * Validate attempt number
     * 
     * @param attemptNumber attempt number to validate
     * @return validated attempt number
     * @throws IllegalArgumentException if attempt number is invalid
     */
    private int validateAttemptNumber(int attemptNumber) {
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("Attempt number must be positive: " + attemptNumber);
        }
        if (attemptNumber > 10) {
            throw new IllegalArgumentException("Attempt number cannot exceed 10: " + attemptNumber);
        }
        return attemptNumber;
    }
    
    // Getters
    
    public UUID getAttemptId() {
        return attemptId;
    }
    
    public PaymentId getPaymentId() {
        return paymentId;
    }
    
    public PaymentStatus getStatus() {
        return status;
    }
    
    public Instant getAttemptedAt() {
        return attemptedAt;
    }
    
    public Instant getCompletedAt() {
        return completedAt;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }
    
    public int getAttemptNumber() {
        return attemptNumber;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PaymentAttempt that = (PaymentAttempt) obj;
        return Objects.equals(attemptId, that.attemptId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(attemptId);
    }
    
    @Override
    public String toString() {
        return String.format("PaymentAttempt{attemptId=%s, paymentId=%s, attemptNumber=%d, status=%s}",
            attemptId, paymentId, attemptNumber, status);
    }
}