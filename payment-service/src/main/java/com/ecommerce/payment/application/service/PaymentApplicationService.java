package com.ecommerce.payment.application.service;

import com.ecommerce.payment.application.dto.PaymentQueryResponse;
import com.ecommerce.payment.application.dto.PaymentResponse;
import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.application.usecase.GetPaymentUseCase;
import com.ecommerce.payment.application.usecase.ProcessPaymentUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Payment Application Service
 * 
 * Main application service that coordinates payment operations.
 * Acts as a facade for all payment-related use cases.
 * 
 * Application Layer:
 * - Provides unified interface for payment operations
 * - Coordinates between different use cases
 * - Handles cross-cutting concerns like logging and validation
 * - Manages transaction boundaries
 */
@Service
public class PaymentApplicationService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentApplicationService.class);
    
    private final ProcessPaymentUseCase processPaymentUseCase;
    private final GetPaymentUseCase getPaymentUseCase;
    
    /**
     * Constructor with dependency injection
     */
    public PaymentApplicationService(
            ProcessPaymentUseCase processPaymentUseCase,
            GetPaymentUseCase getPaymentUseCase) {
        this.processPaymentUseCase = Objects.requireNonNull(processPaymentUseCase, 
            "Process payment use case cannot be null");
        this.getPaymentUseCase = Objects.requireNonNull(getPaymentUseCase, 
            "Get payment use case cannot be null");
    }
    
    /**
     * Process a payment request
     * 
     * @param request payment processing request
     * @return payment response
     */
    public Mono<PaymentResponse> processPayment(ProcessPaymentRequest request) {
        logger.info("Processing payment request for order: {}", request.orderId());
        
        return validateRequest(request)
            .then(processPaymentUseCase.execute(request))
            .doOnSuccess(response -> logger.info("Payment request processed successfully for order: {} with status: {}", 
                request.orderId(), response.status()))
            .doOnError(error -> logger.error("Payment request processing failed for order: {}", 
                request.orderId(), error));
    }
    
    /**
     * Get payment information by payment ID
     * 
     * @param paymentId payment identifier
     * @return payment query response
     */
    public Mono<PaymentQueryResponse> getPayment(String paymentId) {
        logger.info("Retrieving payment information for payment ID: {}", paymentId);
        
        return validatePaymentId(paymentId)
            .then(getPaymentUseCase.execute(paymentId))
            .doOnSuccess(response -> logger.info("Payment information retrieved successfully for payment ID: {}", 
                paymentId))
            .doOnError(error -> logger.error("Failed to retrieve payment information for payment ID: {}", 
                paymentId, error));
    }
    
    /**
     * Get payment information by order ID
     * 
     * @param orderId order identifier
     * @return payment query response
     */
    public Mono<PaymentQueryResponse> getPaymentByOrderId(String orderId) {
        logger.info("Retrieving payment information for order ID: {}", orderId);
        
        return validateOrderId(orderId)
            .then(getPaymentUseCase.executeByOrderId(orderId))
            .doOnSuccess(response -> logger.info("Payment information retrieved successfully for order ID: {}", 
                orderId))
            .doOnError(error -> logger.error("Failed to retrieve payment information for order ID: {}", 
                orderId, error));
    }
    
    /**
     * Validate payment processing request
     * 
     * @param request payment request to validate
     * @return validation result
     */
    private Mono<Void> validateRequest(ProcessPaymentRequest request) {
        return Mono.fromRunnable(() -> {
            if (request == null) {
                throw new IllegalArgumentException("Payment request cannot be null");
            }
            // Additional validation is handled by the record constructor
        });
    }
    
    /**
     * Validate payment ID
     * 
     * @param paymentId payment ID to validate
     * @return validation result
     */
    private Mono<Void> validatePaymentId(String paymentId) {
        return Mono.fromRunnable(() -> {
            if (paymentId == null || paymentId.trim().isEmpty()) {
                throw new IllegalArgumentException("Payment ID cannot be null or empty");
            }
        });
    }
    
    /**
     * Validate order ID
     * 
     * @param orderId order ID to validate
     * @return validation result
     */
    private Mono<Void> validateOrderId(String orderId) {
        return Mono.fromRunnable(() -> {
            if (orderId == null || orderId.trim().isEmpty()) {
                throw new IllegalArgumentException("Order ID cannot be null or empty");
            }
        });
    }
}