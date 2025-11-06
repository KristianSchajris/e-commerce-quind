package com.ecommerce.order.application.query;

import com.ecommerce.order.domain.valueobject.CustomerId;

import java.util.Objects;

/**
 * Get Orders By Customer Query
 * 
 * Query for retrieving orders for a specific customer with pagination.
 * Part of CQRS pattern implementation.
 * 
 * Design Patterns Applied:
 * - Query Pattern: Encapsulates customer orders retrieval request
 * - Value Object Pattern: Immutable query with validation
 * 
 * CQRS:
 * - Read side query for customer orders retrieval
 * - Contains customer identifier and pagination parameters
 */
public record GetOrdersByCustomerQuery(
    CustomerId customerId,
    int page,
    int size,
    String correlationId
) {
    
    /**
     * Constructor with validation
     */
    public GetOrdersByCustomerQuery {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative: " + page);
        }
        
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive: " + size);
        }
        
        if (size > 100) {
            throw new IllegalArgumentException("Page size cannot exceed 100: " + size);
        }
        
        if (correlationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Correlation ID cannot be empty");
        }
    }
    
    /**
     * Factory method for creating query
     * 
     * @param customerId customer identifier
     * @param page page number (0-based)
     * @param size page size
     * @param correlationId correlation ID
     * @return GetOrdersByCustomerQuery instance
     */
    public static GetOrdersByCustomerQuery of(CustomerId customerId, int page, int size, String correlationId) {
        return new GetOrdersByCustomerQuery(customerId, page, size, correlationId);
    }
    
    /**
     * Factory method with default pagination
     * 
     * @param customerId customer identifier
     * @param correlationId correlation ID
     * @return GetOrdersByCustomerQuery instance with default pagination (page 0, size 20)
     */
    public static GetOrdersByCustomerQuery withDefaults(CustomerId customerId, String correlationId) {
        return new GetOrdersByCustomerQuery(customerId, 0, 20, correlationId);
    }
    
    /**
     * Calculate offset for database queries
     * 
     * @return offset value
     */
    public int getOffset() {
        return page * size;
    }
    
    /**
     * Check if this is the first page
     * 
     * @return true if page is 0
     */
    public boolean isFirstPage() {
        return page == 0;
    }
}