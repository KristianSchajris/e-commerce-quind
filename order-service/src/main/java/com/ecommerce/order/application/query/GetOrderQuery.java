package com.ecommerce.order.application.query;

import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.Objects;

/**
 * Get Order Query
 * 
 * Query for retrieving a single order by ID.
 * Part of CQRS pattern implementation.
 * 
 * Design Patterns Applied:
 * - Query Pattern: Encapsulates order retrieval request
 * - Value Object Pattern: Immutable query with validation
 * 
 * CQRS:
 * - Read side query for single order retrieval
 * - Contains identifier for order lookup
 */
public record GetOrderQuery(
    OrderId orderId,
    String correlationId
) {
    
    /**
     * Constructor with validation
     */
    public GetOrderQuery {
        Objects.requireNonNull(orderId, "Order ID cannot be null");
        Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        
        if (correlationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Correlation ID cannot be empty");
        }
    }
    
    /**
     * Factory method for creating query
     * 
     * @param orderId order identifier
     * @param correlationId correlation ID
     * @return GetOrderQuery instance
     */
    public static GetOrderQuery of(OrderId orderId, String correlationId) {
        return new GetOrderQuery(orderId, correlationId);
    }
}