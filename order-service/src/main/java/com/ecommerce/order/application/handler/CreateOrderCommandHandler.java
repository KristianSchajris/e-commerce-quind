package com.ecommerce.order.application.handler;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.domain.port.EventPublisher;
import com.ecommerce.order.domain.port.OrderRepository;
import com.ecommerce.order.domain.valueobject.OrderId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Create Order Command Handler
 * 
 * Handles the creation of new orders in the system.
 * Implements CQRS pattern for write operations.
 * 
 * Design Patterns Applied:
 * - Command Handler Pattern: Processes create order commands
 * - Dependency Inversion Principle: Depends on abstractions (ports)
 * - Single Responsibility Principle: Only handles order creation
 * 
 * CQRS:
 * - Write side handler for order creation
 * - Coordinates domain logic and infrastructure
 */
@Component
public class CreateOrderCommandHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(CreateOrderCommandHandler.class);
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    public CreateOrderCommandHandler(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
    }
    
    /**
     * Handle create order command
     * 
     * @param command create order command
     * @return order ID of created order
     */
    public Mono<OrderId> handle(CreateOrderCommand command) {
        logger.info("Processing create order command for customer: {} with correlation ID: {}", 
            command.customerId(), command.correlationId());
        
        return Mono.fromCallable(() -> createOrderFromCommand(command))
            .doOnNext(order -> logger.debug("Created order aggregate: {}", order.getOrderId()))
            .flatMap(this::saveOrderAndPublishEvents)
            .doOnSuccess(orderId -> logger.info("Successfully created order: {} for customer: {}", 
                orderId, command.customerId()))
            .doOnError(error -> logger.error("Failed to create order for customer: {} with correlation ID: {}", 
                command.customerId(), command.correlationId(), error));
    }
    
    /**
     * Create order aggregate from command
     * 
     * @param command create order command
     * @return order aggregate
     */
    private Order createOrderFromCommand(CreateOrderCommand command) {
        // Convert command items to domain entities
        List<OrderItem> orderItems = command.items().stream()
            .map(itemCommand -> OrderItem.of(
                itemCommand.productId(),
                itemCommand.productName(),
                itemCommand.quantity(),
                itemCommand.unitPrice()
            ))
            .collect(Collectors.toList());
        
        // Create order aggregate using factory method
        return Order.create(
            command.customerId(),
            orderItems,
            command.shippingAddress(),
            command.correlationId()
        );
    }
    
    /**
     * Save order and publish domain events
     * 
     * @param order order aggregate
     * @return order ID
     */
    private Mono<OrderId> saveOrderAndPublishEvents(Order order) {
        return orderRepository.save(order)
            .flatMap(savedOrder -> publishDomainEvents(savedOrder)
                .thenReturn(savedOrder.getOrderId()))
            .doOnSuccess(orderId -> logger.debug("Saved order and published events for: {}", orderId));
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
}