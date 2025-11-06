package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.CancelOrderCommand;
import com.ecommerce.order.application.handler.CancelOrderCommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Cancel Order Use Case
 * 
 * Orchestrates the order cancellation process.
 * Implements application service pattern.
 * 
 * Design Patterns Applied:
 * - Use Case Pattern: Encapsulates application-specific business rules
 * - Facade Pattern: Provides simplified interface for order cancellation
 * - Single Responsibility Principle: Only handles order cancellation orchestration
 * 
 * Application Layer:
 * - Coordinates between domain and infrastructure
 * - Implements application-specific logic
 * - Handles cross-cutting concerns
 */
@Service
public class CancelOrderUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CancelOrderUseCase.class);
    
    private final CancelOrderCommandHandler commandHandler;
    
    /**
     * Constructor with dependency injection
     * 
     * @param commandHandler cancel order command handler
     */
    public CancelOrderUseCase(CancelOrderCommandHandler commandHandler) {
        this.commandHandler = Objects.requireNonNull(commandHandler, "Command handler cannot be null");
    }
    
    /**
     * Execute order cancellation use case
     * 
     * @param command cancel order command
     * @return completion signal
     */
    public Mono<Void> execute(CancelOrderCommand command) {
        logger.info("Executing cancel order use case for order: {} by: {} with correlation ID: {}", 
            command.orderId(), command.cancelledBy(), command.correlationId());
        
        return validateCommand(command)
            .then(commandHandler.handle(command))
            .doOnSuccess(unused -> logger.info("Cancel order use case completed successfully. Order ID: {} cancelled by: {}", 
                command.orderId(), command.cancelledBy()))
            .doOnError(error -> logger.error("Cancel order use case failed for order: {} by: {} with correlation ID: {}", 
                command.orderId(), command.cancelledBy(), command.correlationId(), error));
    }
    
    /**
     * Validate command before processing
     * 
     * @param command cancel order command
     * @return validation result
     */
    private Mono<Void> validateCommand(CancelOrderCommand command) {
        return Mono.fromRunnable(() -> {
            logger.debug("Validating cancel order command for order: {}", command.orderId());
            
            // Validate cancellation reason
            if (command.reason().length() < 5) {
                throw new IllegalArgumentException("Cancellation reason must be at least 5 characters long");
            }
            
            if (command.reason().length() > 500) {
                throw new IllegalArgumentException("Cancellation reason cannot exceed 500 characters");
            }
            
            // Validate cancelled by
            if (!isValidCancelledBy(command.cancelledBy())) {
                throw new IllegalArgumentException("Invalid cancelled by value: " + command.cancelledBy());
            }
            
            logger.debug("Cancel order command validation passed for order: {}", command.orderId());
        });
    }
    
    /**
     * Validate cancelled by value
     * 
     * @param cancelledBy cancelled by value to validate
     * @return true if valid
     */
    private boolean isValidCancelledBy(String cancelledBy) {
        return switch (cancelledBy.toUpperCase()) {
            case "CUSTOMER", "SYSTEM", "ADMIN", "SUPPORT" -> true;
            default -> false;
        };
    }
}