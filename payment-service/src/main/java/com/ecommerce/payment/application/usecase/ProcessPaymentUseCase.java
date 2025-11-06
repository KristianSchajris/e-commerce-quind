package com.ecommerce.payment.application.usecase;

import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.application.dto.PaymentResponse;
import com.ecommerce.payment.application.mapper.PaymentMapper;
import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.service.PaymentProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.UUID;

/**
 * Process Payment Use Case
 * 
 * Application service that orchestrates payment processing.
 * Coordinates between domain services and handles the complete payment flow.
 * 
 * Application Layer:
 * - Orchestrates business operations
 * - Handles cross-cutting concerns
 * - Manages transaction boundaries
 * - Converts between DTOs and domain objects
 */
@Service
public class ProcessPaymentUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ProcessPaymentUseCase.class);
    
    private final PaymentProcessor paymentProcessor;
    private final PaymentMapper paymentMapper;
    
    /**
     * Constructor with dependency injection
     */
    public ProcessPaymentUseCase(
            PaymentProcessor paymentProcessor,
            PaymentMapper paymentMapper) {
        this.paymentProcessor = Objects.requireNonNull(paymentProcessor, "Payment processor cannot be null");
        this.paymentMapper = Objects.requireNonNull(paymentMapper, "Payment mapper cannot be null");
    }
    
    /**
     * Execute payment processing
     * 
     * @param request payment processing request
     * @return payment response
     */
    public Mono<PaymentResponse> execute(ProcessPaymentRequest request) {
        logger.info("Processing payment for order: {} with amount: {} {}", 
            request.orderId(), request.amount(), request.currency());
        
        return Mono.fromCallable(() -> {
                // Convert DTO to domain object
                Payment payment = paymentMapper.toDomain(request);
                
                // Generate correlation ID if not provided
                String correlationId = request.correlationId() != null ? 
                    request.correlationId() : generateCorrelationId();
                
                return new PaymentProcessingContext(payment, correlationId);
            })
            .flatMap(context -> processPayment(context))
            .map(paymentMapper::toResponse)
            .doOnSuccess(response -> logger.info("Payment processing completed for order: {} with status: {}", 
                request.orderId(), response.status()))
            .doOnError(error -> logger.error("Payment processing failed for order: {}", 
                request.orderId(), error));
    }
    
    /**
     * Process payment using domain service
     * 
     * @param context payment processing context
     * @return processed payment
     */
    private Mono<Payment> processPayment(PaymentProcessingContext context) {
        return paymentProcessor.processPayment(context.payment(), context.correlationId())
            .map(result -> {
                // The payment domain object is already updated by the processor
                return context.payment();
            })
            .onErrorResume(error -> {
                logger.error("Payment processing failed for payment: {} with correlation ID: {}", 
                    context.payment().getPaymentId(), context.correlationId(), error);
                
                // Return the payment in its current state (likely failed)
                return Mono.just(context.payment());
            });
    }
    
    /**
     * Generate correlation ID for tracing
     * 
     * @return unique correlation ID
     */
    private String generateCorrelationId() {
        return "PAY_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Payment Processing Context
     * 
     * Internal context object for payment processing
     */
    private record PaymentProcessingContext(
        Payment payment,
        String correlationId
    ) {}
}