package com.ecommerce.payment.application.usecase;

import com.ecommerce.payment.application.dto.PaymentQueryResponse;
import com.ecommerce.payment.application.mapper.PaymentMapper;
import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.valueobject.PaymentId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Get Payment Use Case
 * 
 * Application service for retrieving payment information.
 * Handles payment queries and returns detailed payment data.
 * 
 * Application Layer:
 * - Orchestrates payment retrieval operations
 * - Handles data transformation
 * - Manages query operations
 */
@Service
public class GetPaymentUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(GetPaymentUseCase.class);
    
    private final PaymentMapper paymentMapper;
    // TODO: Add PaymentRepository when persistence layer is implemented
    // private final PaymentRepository paymentRepository;
    
    /**
     * Constructor with dependency injection
     */
    public GetPaymentUseCase(PaymentMapper paymentMapper) {
        this.paymentMapper = Objects.requireNonNull(paymentMapper, "Payment mapper cannot be null");
    }
    
    /**
     * Execute payment retrieval by payment ID
     * 
     * @param paymentId payment identifier
     * @return payment query response
     */
    public Mono<PaymentQueryResponse> execute(String paymentId) {
        logger.info("Retrieving payment information for payment ID: {}", paymentId);
        
        return Mono.fromCallable(() -> PaymentId.of(paymentId))
            .flatMap(this::findPayment)
            .map(paymentMapper::toQueryResponse)
            .doOnSuccess(response -> logger.info("Payment information retrieved for payment ID: {}", paymentId))
            .doOnError(error -> logger.error("Failed to retrieve payment information for payment ID: {}", 
                paymentId, error));
    }
    
    /**
     * Execute payment retrieval by order ID
     * 
     * @param orderId order identifier
     * @return payment query response
     */
    public Mono<PaymentQueryResponse> executeByOrderId(String orderId) {
        logger.info("Retrieving payment information for order ID: {}", orderId);
        
        return findPaymentByOrderId(orderId)
            .map(paymentMapper::toQueryResponse)
            .doOnSuccess(response -> logger.info("Payment information retrieved for order ID: {}", orderId))
            .doOnError(error -> logger.error("Failed to retrieve payment information for order ID: {}", 
                orderId, error));
    }
    
    /**
     * Find payment by payment ID
     * 
     * @param paymentId payment identifier
     * @return payment domain object
     */
    private Mono<Payment> findPayment(PaymentId paymentId) {
        // TODO: Implement repository call when persistence layer is available
        // return paymentRepository.findById(paymentId);
        
        // For now, return empty to indicate not found
        return Mono.error(new PaymentNotFoundException("Payment not found with ID: " + paymentId.toString()));
    }
    
    /**
     * Find payment by order ID
     * 
     * @param orderId order identifier
     * @return payment domain object
     */
    private Mono<Payment> findPaymentByOrderId(String orderId) {
        // TODO: Implement repository call when persistence layer is available
        // return paymentRepository.findByOrderId(new OrderId(orderId));
        
        // For now, return empty to indicate not found
        return Mono.error(new PaymentNotFoundException("Payment not found for order ID: " + orderId));
    }
    
    /**
     * Payment Not Found Exception
     */
    public static class PaymentNotFoundException extends RuntimeException {
        public PaymentNotFoundException(String message) {
            super(message);
        }
    }
}