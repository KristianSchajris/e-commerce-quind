package com.ecommerce.order.infrastructure.persistence.repository;

import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.Long;

/**
 * R2DBC Order Entity Repository
 * 
 * Spring Data R2DBC repository for OrderEntity persistence operations.
 * Provides reactive database access for order data.
 * 
 * Design Patterns Applied:
 * - Repository Pattern: Encapsulates data access logic
 * - Reactive Pattern: Non-blocking database operations
 * 
 * Infrastructure Layer:
 * - Framework-specific repository implementation
 * - Uses Spring Data R2DBC for reactive database access
 */
@Repository
public interface R2dbcOrderEntityRepository extends R2dbcRepository<OrderEntity, Long> {
    
    /**
     * Find orders by customer ID
     * 
     * @param customerId customer identifier
     * @return flux of order entities
     */
    Flux<OrderEntity> findByCustomerId(Long customerId);
    
    /**
     * Find orders by customer ID with pagination
     * 
     * @param customerId customer identifier
     * @param pageable pagination parameters
     * @return flux of order entities
     */
    Flux<OrderEntity> findByCustomerId(Long customerId, Pageable pageable);
    
    /**
     * Count orders by customer ID
     * 
     * @param customerId customer identifier
     * @return count of orders
     */
    Mono<Long> countByCustomerId(Long customerId);
    
    /**
     * Find orders by status
     * 
     * @param status order status
     * @return flux of order entities
     */
    Flux<OrderEntity> findByStatus(String status);
    
    /**
     * Find orders by customer ID and status
     * 
     * @param customerId customer identifier
     * @param status order status
     * @return flux of order entities
     */
    Flux<OrderEntity> findByCustomerIdAndStatus(Long customerId, String status);
}