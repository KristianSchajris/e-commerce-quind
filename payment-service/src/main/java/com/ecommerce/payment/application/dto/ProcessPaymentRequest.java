package com.ecommerce.payment.application.dto;

import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Process Payment Request DTO
 * 
 * Data Transfer Object for payment processing requests.
 * Contains all necessary information to initiate a payment.
 */
public record ProcessPaymentRequest(
    @NotNull(message = "Order ID cannot be null")
    String orderId,
    
    @NotNull(message = "Amount cannot be null")
    @Positive(message = "Amount must be positive")
    BigDecimal amount,
    
    @NotNull(message = "Currency cannot be null")
    String currency,
    
    @NotNull(message = "Payment method cannot be null")
    PaymentMethod paymentMethod,
    
    String correlationId,
    String description
) {
    
    /**
     * Constructor with validation
     */
    public ProcessPaymentRequest {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
    }
}