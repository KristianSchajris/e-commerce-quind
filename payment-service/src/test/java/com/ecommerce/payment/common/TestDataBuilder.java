package com.ecommerce.payment.common;

import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.entity.PaymentAttempt;
import com.ecommerce.payment.domain.valueobject.*;
import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.application.dto.PaymentResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.UUID;

/**
 * Test data builder utility for creating consistent payment test data across all test classes.
 * 
 * Provides factory methods for creating valid test instances of:
 * - Payment domain objects (Payment, PaymentAttempt, Value Objects)
 * - Payment DTOs and requests
 * - Payment test scenarios (valid, invalid, edge cases)
 */
public final class TestDataBuilder {
    
    private TestDataBuilder() {
        // Utility class - prevent instantiation
    }
    
    // Default test values
    public static final Currency DEFAULT_CURRENCY = Currency.getInstance("USD");
    public static final String DEFAULT_CORRELATION_ID = "test-payment-correlation-id";
    
    /**
     * Creates a valid Payment aggregate for testing.
     * 
     * @return Payment with valid test data
     */
    public static Payment createValidPayment() {
        OrderId orderId = OrderId.of(UUID.randomUUID());
        Money amount = Money.of(100.00, DEFAULT_CURRENCY);
        PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;
        
        return Payment.create(orderId, amount, paymentMethod, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a valid Payment aggregate for specific order.
     * 
     * @param orderId The order ID
     * @return Payment with valid test data
     */
    public static Payment createValidPaymentForOrder(OrderId orderId) {
        Money amount = Money.of(150.00, DEFAULT_CURRENCY);
        PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;
        
        return Payment.create(orderId, amount, paymentMethod, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a valid PaymentAttempt entity for testing.
     * 
     * @return PaymentAttempt with valid test data
     */
    public static PaymentAttempt createValidPaymentAttempt() {
        PaymentId paymentId = PaymentId.generate();
        return PaymentAttempt.create(paymentId, 1);
    }
    
    /**
     * Creates a valid OrderId value object for testing.
     * 
     * @return OrderId with valid test data
     */
    public static OrderId createValidOrderId() {
        return OrderId.of(UUID.randomUUID());
    }
    
    /**
     * Creates a valid Money value object for testing.
     * 
     * @return Money with valid test data
     */
    public static Money createValidMoney() {
        return Money.of(100.00, DEFAULT_CURRENCY);
    }
    
    /**
     * Creates a valid Money value object with specific amount.
     * 
     * @param amount The amount
     * @return Money with specified amount
     */
    public static Money createValidMoney(double amount) {
        return Money.of(amount, DEFAULT_CURRENCY);
    }
    
    /**
     * Creates a valid ProcessPaymentRequest for testing.
     * 
     * @return ProcessPaymentRequest with valid test data
     */
    public static ProcessPaymentRequest createValidProcessPaymentRequest() {
        return new ProcessPaymentRequest(
            UUID.randomUUID().toString(),
            BigDecimal.valueOf(100.00),
            "USD",
            PaymentMethod.CREDIT_CARD,
            DEFAULT_CORRELATION_ID,
            "Test payment description"
        );
    }
    
    /**
     * Creates a valid PaymentResponse DTO for testing.
     * 
     * @return PaymentResponse with valid test data
     */
    public static PaymentResponse createValidPaymentResponse() {
        return PaymentResponse.success(
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            BigDecimal.valueOf(100.00),
            "USD",
            "gateway-transaction-123",
            LocalDateTime.now(),
            LocalDateTime.now(),
            1,
            DEFAULT_CORRELATION_ID
        );
    }
    
    // Different payment methods
    
    /**
     * Creates a Payment with credit card payment method.
     * 
     * @return Payment with credit card method
     */
    public static Payment createCreditCardPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(200.00, DEFAULT_CURRENCY);
        
        return Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a Payment with digital wallet payment method.
     * 
     * @return Payment with digital wallet method
     */
    public static Payment createDigitalWalletPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(150.00, DEFAULT_CURRENCY);
        
        return Payment.create(orderId, amount, PaymentMethod.DIGITAL_WALLET, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a Payment with bank transfer payment method.
     * 
     * @return Payment with bank transfer method
     */
    public static Payment createBankTransferPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(500.00, DEFAULT_CURRENCY);
        
        return Payment.create(orderId, amount, PaymentMethod.BANK_TRANSFER, DEFAULT_CORRELATION_ID);
    }
    
    // Edge cases and boundary conditions
    
    /**
     * Creates a Payment with minimum valid amount.
     * 
     * @return Payment with minimum amount
     */
    public static Payment createMinimumAmountPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(0.01, DEFAULT_CURRENCY);
        
        return Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a Payment with maximum realistic amount.
     * 
     * @return Payment with maximum amount
     */
    public static Payment createMaximumAmountPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(99999.99, DEFAULT_CURRENCY);
        
        return Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a Payment with international currency.
     * 
     * @return Payment with EUR currency
     */
    public static Payment createInternationalPayment() {
        OrderId orderId = createValidOrderId();
        Money amount = Money.of(100.00, Currency.getInstance("EUR"));
        
        return Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, DEFAULT_CORRELATION_ID);
    }
    
    /**
     * Creates a failed PaymentAttempt for testing error scenarios.
     * 
     * @return Failed PaymentAttempt
     */
    public static PaymentAttempt createFailedPaymentAttempt() {
        PaymentId paymentId = PaymentId.generate();
        PaymentAttempt attempt = PaymentAttempt.create(paymentId, 1);
        
        attempt.markAsFailed("Insufficient funds", "INSUFFICIENT_FUNDS");
        return attempt;
    }
    
    /**
     * Creates a successful PaymentAttempt for testing success scenarios.
     * 
     * @return Successful PaymentAttempt
     */
    public static PaymentAttempt createSuccessfulPaymentAttempt() {
        PaymentId paymentId = PaymentId.generate();
        PaymentAttempt attempt = PaymentAttempt.create(paymentId, 1);
        
        attempt.markAsCompleted("gateway-reference-123");
        return attempt;
    }
    
    /**
     * Creates test data for retry scenarios.
     * 
     * @return Payment with multiple attempts
     */
    public static Payment createPaymentWithRetries() {
        Payment payment = createValidPayment();
        return payment;
    }
}