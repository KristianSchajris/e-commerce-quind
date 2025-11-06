package com.ecommerce.order.application.handler;

import com.ecommerce.order.application.query.GetOrdersByCustomerQuery;
import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.port.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * Get Orders By Customer Query Handler
 * 
 * Handles retrieval of orders for a specific customer with pagination.
 * Implements CQRS pattern for read operations.
 * 
 * Design Patterns Applied:
 * - Query Handler Pattern: Processes customer orders queries
 * - Dependency Inversion Principle: Depends on abstractions (ports)
 * - Single Responsibility Principle: Only handles customer orders retrieval
 * 
 * CQRS:
 * - Read side handler for customer orders retrieval
 * - Optimized for query operations with pagination
 */
@Component
public class GetOrdersByCustomerQueryHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GetOrdersByCustomerQueryHandler.class);
    
    private final OrderRepository orderRepository;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderRepository order repository port
     */
    public GetOrdersByCustomerQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository cannot be null");
    }
    
    /**
     * Handle get orders by customer query
     * 
     * @param query get orders by customer query
     * @return flux of orders for the customer
     */
    public Flux<Order> handle(GetOrdersByCustomerQuery query) {
        logger.debug("Processing get orders by customer query for customer: {} (page: {}, size: {}) with correlation ID: {}", 
            query.customerId(), query.page(), query.size(), query.correlationId());
        
        return orderRepository.findByCustomerId(query.customerId(), query.page(), query.size())
            .doOnNext(order -> logger.debug("Found order: {} for customer: {}", 
                order.getOrderId(), order.getCustomerId()))
            .doOnComplete(() -> logger.info("Successfully retrieved orders for customer: {} (page: {}, size: {}) with correlation ID: {}", 
                query.customerId(), query.page(), query.size(), query.correlationId()))
            .doOnError(error -> logger.error("Failed to retrieve orders for customer: {} (page: {}, size: {}) with correlation ID: {}", 
                query.customerId(), query.page(), query.size(), query.correlationId(), error));
    }
}