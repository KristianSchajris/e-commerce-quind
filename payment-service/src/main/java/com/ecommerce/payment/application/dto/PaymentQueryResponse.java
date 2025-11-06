package com.ecommerce.payment.application.dto;

import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import com.ecommerce.payment.domain.valueobject.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Payment Query Response DTO
 * 
 * Data Transfer Object for payment query responses.
 * Contains detailed payment information including attempts.
 */
public record PaymentQueryResponse(
    String paymentId,
    String orderId,
    BigDecimal amount,
    String currency,
    PaymentMethod paymentMethod,
    PaymentStatus status,
    String gatewayTransactionId,
    String errorCode,
    String errorMessage,
    String description,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime updatedAt,
    
    int attemptCount,
    String correlationId,
    List<PaymentAttemptDto> attempts
) {
    
    /**
     * Payment Attempt DTO
     */
    public record PaymentAttemptDto(
        String attemptId,
        int attemptNumber,
        PaymentStatus status,
        String gatewayTransactionId,
        String errorCode,
        String errorMessage,
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime attemptedAt,
        
        int processingTimeMs
    ) {}
}