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
 * Payment Failed Event Handler
 * 
 * Handles PaymentFailed events from the Payment Service.
 * Updates order status to failed and publishes relevant domain events.
 * 
 * Design Patterns Applied:
 * - Event Handler Pattern: Processes external events
 * - Saga Pattern: Coordinates distributed transaction compensation
 * - Single Responsibility Principle: Only handles payment failed events
 * 
 * Event-Driven Architecture:
 * - Reacts to external payment failure events
 * - Maintains order state consistency
 * - Publishes compensation events
 */
@Component
public class PaymentFailedEventHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentFailedEventHandler.class);
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     * @param eventPublisher event publisher port
     */
    public PaymentFailedEventHandler(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
    }
    
    /**
     * Handle payment failed event
     * 
     * @param event payment failed event
     * @return completion signal
     */
    public Mono<Void> handle(PaymentFailedEvent event) {
        logger.info("Processing PaymentFailed event for order: {} with reason: {} and correlation ID: {}", 
            event.getOrderId(), event.getFailureReason(), event.getCorrelationId());
        
        return orderRepository.findById(event.getOrderId())
            .switchIfEmpty(Mono.error(new OrderNotFoundException(
                String.format("Order not found for payment failed event: %s", event.getOrderId()))))
            .flatMap(order -> markOrderAsFailedAndPublishEvents(order, event))
            .doOnSuccess(unused -> logger.info("Successfully processed PaymentFailed event for order: {}", 
                event.getOrderId()))
            .doOnError(error -> logger.error("Failed to process PaymentFailed event for order: {} with correlation ID: {}", 
                event.getOrderId(), event.getCorrelationId(), error));
    }
    
    /**
     * Mark order as failed and publish domain events
     * 
     * @param order order aggregate
     * @param event payment failed event
     * @return completion signal
     */
    private Mono<Void> markOrderAsFailedAndPublishEvents(Order order, PaymentFailedEvent event) {
        return Mono.fromRunnable(() -> {
                // Mark order as failed (this will generate domain events)
                order.markAsFailed(
                    event.getFailureReason(),
                    event.getErrorCode(),
                    "PAYMENT_PROCESSING",
                    event.getCorrelationId(),
                    event.getEventId() // Use payment event ID as causation
                );
                logger.debug("Order {} marked as failed due to payment failure: {}", 
                    order.getOrderId(), event.getFailureReason());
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
     * Payment Failed Event (placeholder)
     * In real implementation, this would be defined in a shared module
     * or received as JSON and deserialized
     */
    public static class PaymentFailedEvent {
        private final OrderId orderId;
        private final String failureReason;
        private final String errorCode;
        private final String correlationId;
        private final String eventId;
        
        public PaymentFailedEvent(OrderId orderId, String failureReason, String errorCode, 
                                String correlationId, String eventId) {
            this.orderId = orderId;
            this.failureReason = failureReason;
            this.errorCode = errorCode;
            this.correlationId = correlationId;
            this.eventId = eventId;
        }
        
        public OrderId getOrderId() { return orderId; }
        public String getFailureReason() { return failureReason; }
        public String getErrorCode() { return errorCode; }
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