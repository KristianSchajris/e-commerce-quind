package com.ecommerce.payment.application.eventhandler;

import com.ecommerce.payment.domain.event.PaymentFailed;
import com.ecommerce.payment.domain.event.PaymentProcessed;
import com.ecommerce.payment.infrastructure.messaging.adapter.KafkaPaymentEventPublisherAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Payment Event Handler
 * 
 * Handles domain events related to payment processing.
 * Coordinates side effects and external integrations.
 * 
 * Application Layer:
 * - Handles domain events
 * - Coordinates external integrations
 * - Manages side effects
 * - Publishes integration events
 */
@Component
public class PaymentEventHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentEventHandler.class);
    private final KafkaPaymentEventPublisherAdapter eventPublisher;
    
    public PaymentEventHandler(KafkaPaymentEventPublisherAdapter eventPublisher) {
        this.eventPublisher = eventPublisher;
    }
    
    /**
     * Handle payment processed event
     * 
     * @param event payment processed domain event
     */
    @EventListener
    public void handlePaymentProcessed(PaymentProcessed event) {
        logger.info("Handling payment processed event for payment: {} and order: {}", 
            event.paymentId(), event.orderId());
        
        // Process the event asynchronously
        processPaymentProcessedEvent(event)
            .doOnSuccess(result -> logger.info("Payment processed event handled successfully for payment: {}", 
                event.paymentId()))
            .doOnError(error -> logger.error("Failed to handle payment processed event for payment: {}", 
                event.paymentId(), error))
            .subscribe(); // Fire and forget
    }
    
    /**
     * Handle payment failed event
     * 
     * @param event payment failed domain event
     */
    @EventListener
    public void handlePaymentFailed(PaymentFailed event) {
        logger.info("Handling payment failed event for payment: {} and order: {} with error: {}", 
            event.paymentId(), event.orderId(), event.errorCode());
        
        // Process the event asynchronously
        processPaymentFailedEvent(event)
            .doOnSuccess(result -> logger.info("Payment failed event handled successfully for payment: {}", 
                event.paymentId()))
            .doOnError(error -> logger.error("Failed to handle payment failed event for payment: {}", 
                event.paymentId(), error))
            .subscribe(); // Fire and forget
    }
    
    /**
     * Process payment processed event
     * 
     * @param event payment processed event
     * @return processing result
     */
    private Mono<Void> processPaymentProcessedEvent(PaymentProcessed event) {
        // 1. Publish integration event to Kafka
        return eventPublisher.publish(event)
            // 2. Update payment cache in Redis (future work)
            // 3. Send notification to notification service (future work)
            // 4. Update order service about payment completion (via Kafka consumer)
            .doOnSuccess(unused -> logger.info("Payment processed event processing completed for payment: {}", event.paymentId()))
            .doOnError(error -> logger.error("Error processing payment processed event {}: {}", event.paymentId(), error.getMessage(), error));
    }
    
    /**
     * Process payment failed event
     * 
     * @param event payment failed event
     * @return processing result
     */
    private Mono<Void> processPaymentFailedEvent(PaymentFailed event) {
        // 1. Publish integration event to Kafka
        return eventPublisher.publish(event)
            // 2. Update payment cache in Redis (future work)
            // 3. Send notification to notification service (future work)
            // 4. Update order service about payment failure (via Kafka consumer)
            // 5. Schedule retry if applicable (future work)
            .doOnSuccess(unused -> logger.info("Payment failed event processing completed for payment: {}", event.paymentId()))
            .doOnError(error -> logger.error("Error processing payment failed event {}: {}", event.paymentId(), error.getMessage(), error));
    }
}