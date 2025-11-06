package com.ecommerce.order.application.saga;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.domain.event.OrderCreated;
import com.ecommerce.order.domain.port.EventPublisher;
import com.ecommerce.order.domain.port.OrderRepository;
import com.ecommerce.order.application.service.OrderInventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

/**
 * Order Processing Saga
 * 
 * Orchestrates the distributed transaction for order processing.
 * Coordinates between Order Service, Payment Service, and other services.
 * 
 * Design Patterns Applied:
 * - Saga Pattern: Manages distributed transactions with compensation
 * - Orchestrator Pattern: Centralized coordination of business process
 * - Event Handler Pattern: Reacts to domain events
 * 
 * Saga Coordination:
 * - Handles OrderCreated events to start the saga
 * - Coordinates inventory validation and payment processing
 * - Implements compensation logic for failures
 */
@Component
public class OrderProcessingSaga {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderProcessingSaga.class);
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    private final OrderInventoryService inventoryService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    public OrderProcessingSaga(OrderRepository orderRepository, EventPublisher eventPublisher, OrderInventoryService inventoryService) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "Order inventory service cannot be null");
    }
    
    /**
     * Handle OrderCreated event to start the saga
     * 
     * @param event order created event
     * @return completion signal
     */
    public Mono<Void> handleOrderCreated(OrderCreated event) {
        logger.info("Starting order processing saga for order: {} with correlation ID: {}", 
            event.getOrderId(), event.getCorrelationId());
        
        return validateInventory(event)
            .flatMap(inventoryValid -> {
                if (inventoryValid) {
                    return confirmOrder(event);
                } else {
                    return compensateOrderCreation(event, "Insufficient inventory");
                }
            })
            .doOnSuccess(unused -> logger.info("Order processing saga step completed for order: {}", 
                event.getOrderId()))
            .doOnError(error -> {
                logger.error("Order processing saga failed for order: {} with correlation ID: {}", 
                    event.getOrderId(), event.getCorrelationId(), error);
                compensateOrderCreation(event, "Saga processing error: " + error.getMessage())
                    .subscribe(); // Fire and forget compensation
            });
    }
    
    /**
     * Validate inventory for the order
     * 
     * @param event order created event
     * @return true if inventory is valid
     */
    private Mono<Boolean> validateInventory(OrderCreated event) {
        logger.debug("Validating inventory for order: {}", event.getOrderId());
        return inventoryService.validateInventory(event.getOrderId());
    }
    
    /**
     * Confirm order after successful inventory validation
     * 
     * @param event order created event
     * @return completion signal
     */
    private Mono<Void> confirmOrder(OrderCreated event) {
        logger.debug("Confirming order: {}", event.getOrderId());
        
        return orderRepository.findById(event.getOrderId())
            .switchIfEmpty(Mono.error(new OrderNotFoundException(
                String.format("Order not found during confirmation: %s", event.getOrderId()))))
            .flatMap(order -> confirmOrderAndPublishEvents(order, event))
            .doOnSuccess(unused -> logger.info("Order {} confirmed successfully", event.getOrderId()));
    }
    
    /**
     * Confirm order and publish events
     * 
     * @param order order aggregate
     * @param event order created event
     * @return completion signal
     */
    private Mono<Void> confirmOrderAndPublishEvents(Order order, OrderCreated event) {
        return Mono.fromRunnable(() -> {
                // Confirm the order (this will generate OrderConfirmed event)
                order.confirm(
                    "CREDIT_CARD", // Default payment method, should come from order
                    event.getCorrelationId(),
                    event.getEventId() // Use order created event as causation
                );
                logger.debug("Order {} confirmed", order.getOrderId());
            })
            .then(orderRepository.save(order))
            .flatMap(this::publishDomainEvents)
            .then();
    }
    
    /**
     * Compensate order creation due to failure
     * 
     * @param event order created event
     * @param reason failure reason
     * @return completion signal
     */
    private Mono<Void> compensateOrderCreation(OrderCreated event, String reason) {
        logger.warn("Compensating order creation for order: {} due to: {}", event.getOrderId(), reason);
        
        return orderRepository.findById(event.getOrderId())
            .switchIfEmpty(Mono.error(new OrderNotFoundException(
                String.format("Order not found during compensation: %s", event.getOrderId()))))
            .flatMap(order -> markOrderAsFailedAndPublishEvents(order, event, reason))
            .doOnSuccess(unused -> logger.info("Order {} compensation completed", event.getOrderId()));
    }
    
    /**
     * Mark order as failed and publish events
     * 
     * @param order order aggregate
     * @param event order created event
     * @param reason failure reason
     * @return completion signal
     */
    private Mono<Void> markOrderAsFailedAndPublishEvents(Order order, OrderCreated event, String reason) {
        return Mono.fromRunnable(() -> {
                // Mark order as failed (this will generate OrderFailed event)
                order.markAsFailed(
                    reason,
                    "SAGA_COMPENSATION",
                    "ORDER_PROCESSING",
                    event.getCorrelationId(),
                    event.getEventId() // Use order created event as causation
                );
                logger.debug("Order {} marked as failed: {}", order.getOrderId(), reason);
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