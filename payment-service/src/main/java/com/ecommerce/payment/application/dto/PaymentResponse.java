package com.ecommerce.payment.application.dto;

import com.ecommerce.payment.domain.valueobject.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment Response DTO
 * 
 * Data Transfer Object for payment responses.
 * Contains payment information returned to clients.
 */
public record PaymentResponse(
    String paymentId,
    String orderId,
    BigDecimal amount,
    String currency,
    PaymentStatus status,
    String gatewayTransactionId,
    String errorCode,
    String errorMessage,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime updatedAt,
    
    int attemptCount,
    String correlationId
) {
    
    /**
     * Create success response
     */
    public static PaymentResponse success(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String currency,
            String gatewayTransactionId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int attemptCount,
            String correlationId) {
        return new PaymentResponse(
            paymentId,
            orderId,
            amount,
            currency,
            PaymentStatus.COMPLETED,
            gatewayTransactionId,
            null,
            null,
            createdAt,
            updatedAt,
            attemptCount,
            correlationId
        );
    }
    
    /**
     * Create failure response
     */
    public static PaymentResponse failure(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String currency,
            String errorCode,
            String errorMessage,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int attemptCount,
            String correlationId) {
        return new PaymentResponse(
            paymentId,
            orderId,
            amount,
            currency,
            PaymentStatus.FAILED,
            null,
            errorCode,
            errorMessage,
            createdAt,
            updatedAt,
            attemptCount,
            correlationId
        );
    }
    
    /**
     * Create processing response
     */
    public static PaymentResponse processing(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String currency,
            LocalDateTime createdAt,
            int attemptCount,
            String correlationId) {
        return new PaymentResponse(
            paymentId,
            orderId,
            amount,
            currency,
            PaymentStatus.PROCESSING,
            null,
            null,
            null,
            createdAt,
            createdAt,
            attemptCount,
            correlationId
        );
    }
}