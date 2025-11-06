package com.ecommerce.order.application.handler;

import com.ecommerce.order.application.command.CancelOrderCommand;
import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.domain.port.EventPublisher;
import com.ecommerce.order.domain.port.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

/**
 * Cancel Order Command Handler
 * 
 * Handles the cancellation of existing orders in the system.
 * Implements CQRS pattern for write operations.
 * 
 * Design Patterns Applied:
 * - Command Handler Pattern: Processes cancel order commands
 * - Dependency Inversion Principle: Depends on abstractions (ports)
 * - Single Responsibility Principle: Only handles order cancellation
 * 
 * CQRS:
 * - Write side handler for order cancellation
 * - Coordinates domain logic and infrastructure
 */
@Component
public class CancelOrderCommandHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(CancelOrderCommandHandler.class);
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    public CancelOrderCommandHandler(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
    }
    
    /**
     * Handle cancel order command
     * 
     * @param command cancel order command
     * @return completion signal
     */
    public Mono<Void> handle(CancelOrderCommand command) {
        logger.info("Processing cancel order command for order: {} by: {} with correlation ID: {}", 
            command.orderId(), command.cancelledBy(), command.correlationId());
        
        return orderRepository.findById(command.orderId())
            .switchIfEmpty(Mono.error(new OrderNotFoundException(
                String.format("Order not found: %s", command.orderId()))))
            .flatMap(order -> cancelOrderAndPublishEvents(order, command))
            .doOnSuccess(unused -> logger.info("Successfully cancelled order: {} by: {}", 
                command.orderId(), command.cancelledBy()))
            .doOnError(error -> logger.error("Failed to cancel order: {} by: {} with correlation ID: {}", 
                command.orderId(), command.cancelledBy(), command.correlationId(), error));
    }
    
    /**
     * Cancel order and publish domain events
     * 
     * @param order order aggregate
     * @param command cancel command
     * @return completion signal
     */
    private Mono<Void> cancelOrderAndPublishEvents(Order order, CancelOrderCommand command) {
        return Mono.fromRunnable(() -> {
                // Cancel the order (this will generate domain events)
                order.cancel(
                    command.reason(),
                    command.cancelledBy(),
                    command.correlationId(),
                    null // No causation ID for direct cancellation
                );
                logger.debug("Order {} cancelled with reason: {}", order.getOrderId(), command.reason());
            })
            .then(orderRepository.save(order))
            .flatMap(this::publishDomainEvents)
            .then();
    }
    
    /**
     * Publish domain events from order aggregate
     * 
     * @param order order aggregate with events
     * @return completion signal
     */
    private Mono<Void> publishDomainEvents(Order order) {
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
     * Exception for order not found scenarios
     */
    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(String message) {
            super(message);
        }
    }
}