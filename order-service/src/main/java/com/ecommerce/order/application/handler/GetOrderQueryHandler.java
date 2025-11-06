package com.ecommerce.order.application.handler;

import com.ecommerce.order.application.query.GetOrderQuery;
import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.port.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Get Order Query Handler
 * 
 * Handles retrieval of single orders by ID.
 * Implements CQRS pattern for read operations.
 * 
 * Design Patterns Applied:
 * - Query Handler Pattern: Processes get order queries
 * - Dependency Inversion Principle: Depends on abstractions (ports)
 * - Single Responsibility Principle: Only handles single order retrieval
 * 
 * CQRS:
 * - Read side handler for single order retrieval
 * - Optimized for query operations
 */
@Component
public class GetOrderQueryHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GetOrderQueryHandler.class);
    
    private final OrderRepository orderRepository;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     */
    public GetOrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
    }
    
    /**
     * Handle get order query
     * 
     * @param query get order query
     * @return order if found, empty if not found
     */
    public Mono<Order> handle(GetOrderQuery query) {
        logger.debug("Processing get order query for order: {} with correlation ID: {}", 
            query.orderId(), query.correlationId());
        
        return orderRepository.findById(query.orderId())
            .doOnNext(order -> logger.debug("Found order: {} for customer: {}", 
                order.getOrderId(), order.getCustomerId()))
            .doOnSuccess(order -> {
                if (order != null) {
                    logger.info("Successfully retrieved order: {} with correlation ID: {}", 
                        query.orderId(), query.correlationId());
                } else {
                    logger.info("Order not found: {} with correlation ID: {}", 
                        query.orderId(), query.correlationId());
                }
            })
            .doOnError(error -> logger.error("Failed to retrieve order: {} with correlation ID: {}", 
                query.orderId(), query.correlationId(), error));
    }
}