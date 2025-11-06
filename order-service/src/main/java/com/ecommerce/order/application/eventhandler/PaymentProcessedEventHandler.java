package com.ecommerce.order.application.eventhandler;

import com.ecommerce.order.domain.aggregate.Order;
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

/**
 * Payment Processed Event Handler
 * 
 * Handles PaymentProcessed events from the Payment Service.
 * Updates order status and publishes relevant domain events.
 * 
 * Design Patterns Applied:
 * - Event Handler Pattern: Processes external events
 * - Saga Pattern: Coordinates distributed transaction
 * - Single Responsibility Principle: Only handles payment processed events
 * 
 * Event-Driven Architecture:
 * - Reacts to external payment events
 * - Maintains order state consistency
 * - Publishes follow-up events
 */
@Component
public class PaymentProcessedEventHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessedEventHandler.class);
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    public PaymentProcessedEventHandler(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
    }
    
    /**
     * Handle payment processed event
     * 
     * @param event payment processed event (as generic domain event for now)
     * @return completion signal
     */
    public Mono<Void> handle(PaymentProcessedEvent event) {
        logger.info("Processing PaymentProcessed event for order: {} with correlation ID: {}", 
            event.getOrderId(), event.getCorrelationId());
        
        return orderRepository.findById(event.getOrderId())
            .switchIfEmpty(Mono.error(new OrderNotFoundException(
                String.format("Order not found for payment processed event: %s", event.getOrderId()))))
            .flatMap(order -> markOrderAsPaidAndPublishEvents(order, event))
            .doOnSuccess(unused -> logger.info("Successfully processed PaymentProcessed event for order: {}", 
                event.getOrderId()))
            .doOnError(error -> logger.error("Failed to process PaymentProcessed event for order: {} with correlation ID: {}", 
                event.getOrderId(), event.getCorrelationId(), error));
    }
    
    /**
     * Mark order as paid and publish domain events
     * 
     * @param order order aggregate
     * @param event payment processed event
     * @return completion signal
     */
    private Mono<Void> markOrderAsPaidAndPublishEvents(Order order, PaymentProcessedEvent event) {
        return Mono.fromRunnable(() -> {
                // Mark order as paid (this will generate domain events if needed)
                order.markAsPaid(
                    event.getCorrelationId(),
                    event.getEventId() // Use payment event ID as causation
                );
                logger.debug("Order {} marked as paid", order.getOrderId());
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
     * Payment Processed Event (placeholder)
     * In real implementation, this would be defined in a shared module
     * or received as JSON and deserialized
     */
    public static class PaymentProcessedEvent {
        private final OrderId orderId;
        private final String correlationId;
        private final String eventId;
        
        public PaymentProcessedEvent(OrderId orderId, String correlationId, String eventId) {
            this.orderId = orderId;
            this.correlationId = correlationId;
            this.eventId = eventId;
        }
        
        public OrderId getOrderId() { return orderId; }
        public String getCorrelationId() { return correlationId; }
        public String getEventId() { return eventId; }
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