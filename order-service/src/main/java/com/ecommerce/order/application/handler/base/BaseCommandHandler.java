package com.ecommerce.order.application.handler.base;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.domain.port.EventPublisher;
import com.ecommerce.order.domain.port.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Base Command Handler Abstract Class
 * 
 * Provides common functionality for all command handlers including:
 * - Domain event handling and publishing
 * - Aggregate persistence logic
 * - Logging and error handling
 * - Command validation framework
 * - Transaction coordination
 * 
 * Application Layer:
 * - Common command handler functionality
 * - CQRS write side patterns
 * - Domain event coordination
 * 
 * @param <C> Command type
 */
public abstract class BaseCommandHandler<C> implements CommandHandler<C> {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    protected final OrderRepository orderRepository;
    protected final EventPublisher eventPublisher;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    protected BaseCommandHandler(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
    }
    
    @Override
    public final Mono<Object> handle(C command) {
        String correlationId = extractCorrelationId(command);
        String commandId = generateCommandId();
        Instant executionTime = Instant.now();
        
        logger.info("Processing {} command with correlation ID: {} and command ID: {}", 
            getCommandType(), correlationId, commandId);
        
        CommandExecutionContext context = new CommandExecutionContext(
            correlationId, commandId, executionTime, extractUserId(command)
        );
        
        return Mono.fromCallable(() -> {
                // Validate command
                validateCommand(command);
                return command;
            })
            .flatMap(validatedCommand -> doHandle(validatedCommand, context))
            .doOnSuccess(result -> logSuccess(command, result, context))
            .doOnError(error -> logError(command, error, context))
            .onErrorResume(throwable -> handleError(throwable, command, context));
    }
    
    /**
     * Save aggregate and publish domain events
     * 
     * @param order order aggregate
     * @return saved aggregate result
     */
    protected Mono<Object> saveAggregateAndPublishEvents(Order order) {
        return orderRepository.save(order)
            .flatMap(savedOrder -> publishDomainEvents(savedOrder)
                .thenReturn(extractResult(savedOrder)))
            .doOnSuccess(result -> logger.debug("Saved aggregate and published events for order: {}", 
                order.getOrderId()));
    }
    
    /**
     * Publish domain events from order aggregate
     * 
     * @param order order aggregate with events
     * @return completion signal
     */
    protected Mono<Void> publishDomainEvents(Order order) {
        List<DomainEvent> events = order.getDomainEvents();
        
        if (events.isEmpty()) {
            logger.debug("No domain events to publish for order: {}", order.getOrderId());
            return Mono.empty();
        }
        
        logger.debug("Publishing {} domain events for order: {}", events.size(), order.getOrderId());
        
        return eventPublisher.publishAll(events)
            .doOnSuccess(unused -> {
                order.markEventsAsCommitted();
                logger.debug("Successfully published events for order: {}", order.getOrderId());
            })
            .doOnError(error -> logger.error("Failed to publish events for order: {}", 
                order.getOrderId(), error));
    }
    
    /**
     * Validate command before processing
     * 
     * @param command command to validate
     * @throws CommandHandlerException if validation fails
     */
    protected void validateCommand(C command) {
        if (command == null) {
            throw new CommandHandlerException("Command cannot be null", getCommandType(), null);
        }
        
        // Delegate to specific validation
        doValidateCommand(command);
    }
    
    /**
     * Handle errors that occur during command processing
     * 
     * @param throwable the error that occurred
     * @param command the original command
     * @param context execution context
     * @return error response
     */
    protected Mono<Object> handleError(Throwable throwable, C command, CommandExecutionContext context) {
        if (throwable instanceof CommandHandlerException) {
            return Mono.error(throwable);
        }
        
        // Wrap unexpected errors
        CommandHandlerException handlerException = new CommandHandlerException(
            "Unexpected error in command handler: " + getCommandType(),
            throwable,
            getCommandType(),
            context.getCorrelationId()
        );
        
        return Mono.error(handlerException);
    }
    
    /**
     * Log successful command execution
     * 
     * @param command original command
     * @param result execution result
     * @param context execution context
     */
    protected void logSuccess(C command, Object result, CommandExecutionContext context) {
        logger.info("Command {} processed successfully with correlation ID: {} in {}ms", 
            getCommandType(), context.getCorrelationId(), context.getExecutionDurationMs());
        
        // Log additional success details if needed
        logSuccessDetails(command, result, context);
    }
    
    /**
     * Log error during command execution
     * 
     * @param command original command
     * @param error error that occurred
     * @param context execution context
     */
    protected void logError(C command, Throwable error, CommandExecutionContext context) {
        logger.error("Command {} failed with correlation ID: {} after {}ms", 
            getCommandType(), context.getCorrelationId(), context.getExecutionDurationMs(), error);
        
        // Log additional error details if needed
        logErrorDetails(command, error, context);
    }
    
    /**
     * Generate unique command ID
     * 
     * @return command ID
     */
    protected String generateCommandId() {
        return "CMD_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Get command type name for logging
     * 
     * @return command type name
     */
    protected String getCommandType() {
        return getClass().getSimpleName().replace("Handler", "");
    }
    
    /**
     * Log additional success details (override if needed)
     * 
     * @param command original command
     * @param result execution result
     * @param context execution context
     */
    protected void logSuccessDetails(C command, Object result, CommandExecutionContext context) {
        // Default implementation does nothing
        // Override in specific command handlers for additional logging
    }
    
    /**
     * Log additional error details (override if needed)
     * 
     * @param command original command
     * @param error error that occurred
     * @param context execution context
     */
    protected void logErrorDetails(C command, Throwable error, CommandExecutionContext context) {
        // Default implementation does nothing
        // Override in specific command handlers for additional logging
    }
    
    /**
     * Extract correlation ID from command
     * 
     * @param command the command
     * @return correlation ID
     */
    protected abstract String extractCorrelationId(C command);
    
    /**
     * Extract user ID from command for auditing
     * 
     * @param command the command
     * @return user ID or null if not available
     */
    protected abstract String extractUserId(C command);
    
    /**
     * Extract result from saved aggregate
     * 
     * @param order saved order aggregate
     * @return result object
     */
    protected abstract Object extractResult(Order order);
    
    /**
     * Perform command-specific validation
     * 
     * @param command the command to validate
     * @throws CommandHandlerException if validation fails
     */
    protected abstract void doValidateCommand(C command);
    
    /**
     * Execute the specific command handling logic
     * 
     * @param command the command
     * @param context execution context
     * @return command result
     */
    protected abstract Mono<Object> doHandle(C command, CommandExecutionContext context);
}