package com.ecommerce.order.domain.port;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.OrderId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Order Repository Port
 * 
 * Repository interface for Order aggregate persistence operations.
 * Follows Repository pattern and Clean Architecture principles.
 * 
 * Design Patterns Applied:
 * - Repository Pattern: Encapsulates data access logic
 * - Port/Adapter Pattern: Domain defines interface, infrastructure implements
 * - Reactive Pattern: Non-blocking operations with Project Reactor
 * 
 * Clean Architecture:
 * - Part of Domain Layer: Defines contract for persistence
 * - Framework Independent: No external dependencies
 * - Dependency Inversion: Domain defines interface, infrastructure implements
 */
public interface OrderRepository {
    
    /**
     * Save order aggregate
     * 
     * @param order order to save
     * @return saved order
     */
    Mono<Order> save(Order order);
    
    /**
     * Find order by ID
     * 
     * @param orderId order identifier
     * @return order if found, empty if not found
     */
    Mono<Order> findById(OrderId orderId);
    
    /**
     * Find orders by customer ID
     * 
     * @param customerId customer identifier
     * @return flux of orders for the customer
     */
    Flux<Order> findByCustomerId(CustomerId customerId);
    
    /**
     * Find orders by customer ID with pagination
     * 
     * @param customerId customer identifier
     * @param page page number (0-based)
     * @param size page size
     * @return flux of orders for the customer
     */
    Flux<Order> findByCustomerId(CustomerId customerId, int page, int size);
    
    /**
     * Check if order exists
     * 
     * @param orderId order identifier
     * @return true if order exists
     */
    Mono<Boolean> existsById(OrderId orderId);
    
    /**
     * Delete order by ID
     * 
     * @param orderId order identifier
     * @return void
     */
    Mono<Void> deleteById(OrderId orderId);
    
    /**
     * Count total orders for customer
     * 
     * @param customerId customer identifier
     * @return total count of orders
     */
    Mono<Long> countByCustomerId(CustomerId customerId);
    
    /**
     * Find all orders (for admin purposes)
     * Use with caution - should include pagination in real scenarios
     * 
     * @return flux of all orders
     */
    Flux<Order> findAll();
    
    /**
     * Find all orders with pagination
     * 
     * @param page page number (0-based)
     * @param size page size
     * @return flux of orders
     */
    Flux<Order> findAll(int page, int size);
    
    /**
     * Count total orders in system
     * 
     * @return total count of orders
     */
    Mono<Long> count();
}