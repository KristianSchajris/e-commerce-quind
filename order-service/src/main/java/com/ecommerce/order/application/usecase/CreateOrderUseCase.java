package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.application.handler.CreateOrderCommandHandler;
import com.ecommerce.order.domain.valueobject.OrderId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Create Order Use Case
 * 
 * Orchestrates the order creation process.
 * Implements application service pattern.
 * 
 * Design Patterns Applied:
 * - Use Case Pattern: Encapsulates application-specific business rules
 * - Facade Pattern: Provides simplified interface for order creation
 * - Single Responsibility Principle: Only handles order creation orchestration
 * 
 * Application Layer:
 * - Coordinates between domain and infrastructure
 * - Implements application-specific logic
 * - Handles cross-cutting concerns
 */
@Service
public class CreateOrderUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreateOrderUseCase.class);
    
    private final CreateOrderCommandHandler commandHandler;
    
    /**
     * Constructor with dependency injection
     * 
     * @param commandHandler create order command handler
     */
    public CreateOrderUseCase(CreateOrderCommandHandler commandHandler) {
        this.commandHandler = Objects.requireNonNull(commandHandler, "Command handler cannot be null");
    }
    
    /**
     * Execute order creation use case
     * 
     * @param command create order command
     * @return order ID of created order
     */
    public Mono<OrderId> execute(CreateOrderCommand command) {
        logger.info("Executing create order use case for customer: {} with correlation ID: {}", 
            command.customerId(), command.correlationId());
        
        return validateCommand(command)
            .then(commandHandler.handle(command))
            .doOnSuccess(orderId -> logger.info("Create order use case completed successfully. Order ID: {} for customer: {}", 
                orderId, command.customerId()))
            .doOnError(error -> logger.error("Create order use case failed for customer: {} with correlation ID: {}", 
                command.customerId(), command.correlationId(), error));
    }
    
    /**
     * Validate command before processing
     * 
     * @param command create order command
     * @return validation result
     */
    private Mono<Void> validateCommand(CreateOrderCommand command) {
        return Mono.fromRunnable(() -> {
            // Additional business validation can be added here
            // For example: customer validation, inventory checks, etc.
            
            logger.debug("Validating create order command for customer: {}", command.customerId());
            // Log computed totals to aid troubleshooting of item count validations
            int totalItemCount = command.getTotalItemCount();
            int itemsSize = command.items().size();
            logger.debug("CreateOrder validation - itemsSize: {}, totalItemCount: {} (quantities sum)", itemsSize, totalItemCount);
            
            // Validate total item count
            if (totalItemCount > 50) {
                logger.warn("Total item count exceeds limit: {} > 50", totalItemCount);
                throw new IllegalArgumentException("Order cannot contain more than 50 items");
            }
            
            // Validate payment method
            if (!isValidPaymentMethod(command.paymentMethod())) {
                throw new IllegalArgumentException("Invalid payment method: " + command.paymentMethod());
            }
            
            logger.debug("Create order command validation passed for customer: {}", command.customerId());
        });
    }
    
    /**
     * Validate payment method
     * 
     * @param paymentMethod payment method to validate
     * @return true if valid
     */
    private boolean isValidPaymentMethod(String paymentMethod) {
        return switch (paymentMethod.toUpperCase()) {
            case "CREDIT_CARD", "DEBIT_CARD", "DIGITAL_WALLET", "BANK_TRANSFER" -> true;
            default -> false;
        };
    }
}