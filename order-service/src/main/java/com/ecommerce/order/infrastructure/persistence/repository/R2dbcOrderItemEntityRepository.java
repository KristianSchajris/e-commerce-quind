package com.ecommerce.order.infrastructure.persistence.repository;

import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.Long;

/**
 * R2DBC Order Item Entity Repository
 * 
 * Spring Data R2DBC repository for OrderItemEntity persistence operations.
 * Provides reactive database access for order item data.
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
public interface R2dbcOrderItemEntityRepository extends R2dbcRepository<OrderItemEntity, Long> {
    
    /**
     * Find order items by order ID
     * 
     * @param orderId order identifier
     * @return flux of order item entities
     */
    Flux<OrderItemEntity> findByOrderId(Long orderId);
    
    /**
     * Delete order items by order ID
     * 
     * @param orderId order identifier
     * @return number of deleted items
     */
    Mono<Long> deleteByOrderId(Long orderId);
    
    /**
     * Count order items by order ID
     * 
     * @param orderId order identifier
     * @return count of order items
     */
    Mono<Long> countByOrderId(Long orderId);
    
    /**
     * Find order items by product ID
     * 
     * @param productId product identifier
     * @return flux of order item entities
     */
    Flux<OrderItemEntity> findByProductId(Long productId);
}