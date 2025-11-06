package com.ecommerce.payment.application.mapper;

import com.ecommerce.payment.application.dto.PaymentQueryResponse;
import com.ecommerce.payment.application.dto.PaymentResponse;
import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.entity.PaymentAttempt;
import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.OrderId;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Payment Mapper
 * 
 * Maps between domain objects and DTOs.
 * Handles conversion logic between different layers.
 */
@Component
public class PaymentMapper {
    
    /**
     * Create Payment domain object from request DTO
     * 
     * @param request process payment request
     * @return Payment domain object
     */
    public Payment toDomain(ProcessPaymentRequest request) {
        OrderId orderId = OrderId.of(request.orderId());
        Money amount = new Money(request.amount(), Currency.getInstance(request.currency()));
        
        return Payment.create(
            orderId,
            amount,
            request.paymentMethod(),
            request.description()
        );
    }
    
    /**
     * Convert Payment domain object to response DTO
     * 
     * @param payment Payment domain object
     * @return PaymentResponse DTO
     */
    public PaymentResponse toResponse(Payment payment) {
        return switch (payment.getStatus()) {
            case COMPLETED -> PaymentResponse.success(
                payment.getPaymentId().toString(),
                payment.getOrderId().toString(),
                payment.getAmount().amount(),
                payment.getAmount().currency().getCurrencyCode(),
                null, // gatewayTransactionId - not available in current Payment model
                toLocalDateTime(payment.getCreatedAt()),
                toLocalDateTime(payment.getLastModifiedAt()),
                payment.getAttemptCount(),
                null // correlationId - not available in current Payment model
            );
            case FAILED -> PaymentResponse.failure(
                payment.getPaymentId().toString(),
                payment.getOrderId().toString(),
                payment.getAmount().amount(),
                payment.getAmount().currency().getCurrencyCode(),
                null, // errorCode - not available in current Payment model
                null, // errorMessage - not available in current Payment model
                toLocalDateTime(payment.getCreatedAt()),
                toLocalDateTime(payment.getLastModifiedAt()),
                payment.getAttemptCount(),
                null // correlationId - not available in current Payment model
            );
            case PROCESSING -> PaymentResponse.processing(
                payment.getPaymentId().toString(),
                payment.getOrderId().toString(),
                payment.getAmount().amount(),
                payment.getAmount().currency().getCurrencyCode(),
                toLocalDateTime(payment.getCreatedAt()),
                payment.getAttemptCount(),
                null // correlationId - not available in current Payment model
            );
            default -> throw new IllegalStateException("Unsupported payment status: " + payment.getStatus());
        };
    }
    
    /**
     * Convert Payment domain object to detailed query response DTO
     * 
     * @param payment Payment domain object
     * @return PaymentQueryResponse DTO
     */
    public PaymentQueryResponse toQueryResponse(Payment payment) {
        List<PaymentQueryResponse.PaymentAttemptDto> attemptDtos = payment.getAttempts()
            .stream()
            .map(this::toAttemptDto)
            .collect(Collectors.toList());
        
        return new PaymentQueryResponse(
            payment.getPaymentId().toString(),
            payment.getOrderId().toString(),
            payment.getAmount().amount(),
            payment.getAmount().currency().getCurrencyCode(),
            payment.getPaymentMethod(),
            payment.getStatus(),
            null, // gatewayTransactionId - not available in current Payment model
            null, // errorCode - not available in current Payment model
            null, // errorMessage - not available in current Payment model
            null, // description - not available in current Payment model
            toLocalDateTime(payment.getCreatedAt()),
            toLocalDateTime(payment.getLastModifiedAt()),
            payment.getAttemptCount(),
            null, // correlationId - not available in current Payment model
            attemptDtos
        );
    }
    
    /**
     * Convert PaymentAttempt to DTO
     * 
     * @param attempt PaymentAttempt domain entity
     * @return PaymentAttemptDto
     */
    private PaymentQueryResponse.PaymentAttemptDto toAttemptDto(PaymentAttempt attempt) {
        return new PaymentQueryResponse.PaymentAttemptDto(
            attempt.getAttemptId().toString(),
            attempt.getAttemptNumber(),
            attempt.getStatus(),
            attempt.getGatewayTransactionId(),
            attempt.getErrorCode(),
            attempt.getErrorMessage(),
            toLocalDateTime(attempt.getAttemptedAt()),
            0 // processingTimeMs - not available in current PaymentAttempt model, using 0 as default
        );
    }
    
    /**
     * Convert Instant to LocalDateTime
     */
    private LocalDateTime toLocalDateTime(Instant instant) {
        return instant != null ? LocalDateTime.ofInstant(instant, ZoneId.systemDefault()) : null;
    }
}