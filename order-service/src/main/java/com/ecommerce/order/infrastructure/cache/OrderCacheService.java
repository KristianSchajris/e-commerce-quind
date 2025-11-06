package com.ecommerce.order.infrastructure.cache;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.OrderId;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Order Cache Service
 * 
 * Provides caching functionality for orders using Redis.
 * Implements namespace separation and graceful degradation.
 * 
 * Design Patterns Applied:
 * - Cache-Aside Pattern: Application manages cache explicitly
 * - Namespace Pattern: Separates cache keys by service
 * - Circuit Breaker Pattern: Graceful degradation when Redis unavailable
 * 
 * Infrastructure Layer:
 * - Provides caching infrastructure for order data
 * - Uses Redis for distributed caching
 * - Implements cache invalidation strategies
 */
@Service
@SuppressWarnings("null") // Suppress null warnings as values are validated and graceful degradation is implemented
public class OrderCacheService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderCacheService.class);
    
    private static final String CACHE_PREFIX = "order-service:";
    private static final String ORDER_KEY_PREFIX = CACHE_PREFIX + "order:";
    private static final String CUSTOMER_ORDERS_KEY_PREFIX = CACHE_PREFIX + "customer-orders:";
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(30);
    private static final Duration CUSTOMER_ORDERS_TTL = Duration.ofMinutes(10);
    
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    /**
     * Constructor with dependency injection
     * 
     * @param redisTemplate reactive Redis template
     * @param objectMapper JSON object mapper
     */
    public OrderCacheService(
            ReactiveRedisTemplate<String, String> redisTemplate,
            ObjectMapper objectMapper) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "Redis template cannot be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "Object mapper cannot be null");
    }
    
    /**
     * Cache order data
     * 
     * @param order order to cache
     * @return completion signal
     */
    @NonNull
    public Mono<Void> cacheOrder(@NonNull Order order) {
        String key = getOrderKey(order.getOrderId());
        
        logger.debug("Caching order: {}", order.getOrderId());
        
        return serializeOrder(order)
            .flatMap(orderJson -> redisTemplate.opsForValue().set(key, orderJson, DEFAULT_TTL))
            .then()
            .doOnSuccess(unused -> logger.debug("Successfully cached order: {}", order.getOrderId()))
            .doOnError(error -> logger.warn("Failed to cache order: {} - {}", order.getOrderId(), error.getMessage()))
            .onErrorResume(error -> {
                logger.warn("Redis unavailable, continuing without caching order: {}", order.getOrderId());
                return Mono.empty(); // Graceful degradation
            });
    }
    
    /**
     * Get cached order
     * 
     * @param orderId order identifier
     * @return cached order if found, empty otherwise
     */
    @NonNull
    public Mono<Order> getCachedOrder(@NonNull OrderId orderId) {
        String key = getOrderKey(orderId);
        
        logger.debug("Getting cached order: {}", orderId);
        
        return redisTemplate.opsForValue().get(key)
            .filter(Objects::nonNull) // Filter out null values
            .flatMap(this::deserializeOrder)
            .doOnNext(order -> logger.debug("Cache hit for order: {}", orderId))
            .doOnError(error -> logger.warn("Failed to get cached order: {} - {}", orderId, error.getMessage()))
            .onErrorResume(error -> {
                logger.debug("Cache miss or error for order: {}, falling back to database", orderId);
                return Mono.empty(); // Graceful degradation
            });
    }
    
    /**
     * Cache customer orders list
     * 
     * @param customerId customer identifier
     * @param orders list of orders
     * @return completion signal
     */
    @NonNull
    public Mono<Void> cacheCustomerOrders(@NonNull CustomerId customerId, @NonNull List<Order> orders) {
        String key = getCustomerOrdersKey(customerId);
        
        logger.debug("Caching {} orders for customer: {}", orders.size(), customerId);
        
        return serializeOrderList(orders)
            .flatMap(ordersJson -> redisTemplate.opsForValue().set(key, ordersJson, CUSTOMER_ORDERS_TTL))
            .then()
            .doOnSuccess(unused -> logger.debug("Successfully cached {} orders for customer: {}", 
                orders.size(), customerId))
            .doOnError(error -> logger.warn("Failed to cache orders for customer: {} - {}", 
                customerId, error.getMessage()))
            .onErrorResume(error -> {
                logger.warn("Redis unavailable, continuing without caching customer orders: {}", customerId);
                return Mono.empty(); // Graceful degradation
            });
    }
    
    /**
     * Get cached customer orders
     * 
     * @param customerId customer identifier
     * @return cached orders if found, empty flux otherwise
     */
    @NonNull
    public Flux<Order> getCachedCustomerOrders(@NonNull CustomerId customerId) {
        String key = getCustomerOrdersKey(customerId);
        
        logger.debug("Getting cached orders for customer: {}", customerId);
        
        return redisTemplate.opsForValue().get(key)
            .filter(Objects::nonNull) // Filter out null values
            .flatMapMany(this::deserializeOrderList)
            .doOnNext(order -> logger.debug("Cache hit for customer orders: {}", customerId))
            .doOnError(error -> logger.warn("Failed to get cached orders for customer: {} - {}", 
                customerId, error.getMessage()))
            .onErrorResume(error -> {
                logger.debug("Cache miss or error for customer orders: {}, falling back to database", customerId);
                return Flux.empty(); // Graceful degradation
            });
    }
    
    /**
     * Invalidate cached order
     * 
     * @param orderId order identifier
     * @return completion signal
     */
    @NonNull
    public Mono<Void> invalidateOrder(@NonNull OrderId orderId) {
        String key = getOrderKey(orderId);
        
        logger.debug("Invalidating cached order: {}", orderId);
        
        return redisTemplate.delete(key)
            .then()
            .doOnSuccess(unused -> logger.debug("Successfully invalidated cached order: {}", orderId))
            .doOnError(error -> logger.warn("Failed to invalidate cached order: {} - {}", 
                orderId, error.getMessage()))
            .onErrorResume(error -> {
                logger.warn("Redis unavailable, continuing without cache invalidation for order: {}", orderId);
                return Mono.empty(); // Graceful degradation
            });
    }
    
    /**
     * Invalidate cached customer orders
     * 
     * @param customerId customer identifier
     * @return completion signal
     */
    @NonNull
    public Mono<Void> invalidateCustomerOrders(@NonNull CustomerId customerId) {
        String key = getCustomerOrdersKey(customerId);
        
        logger.debug("Invalidating cached orders for customer: {}", customerId);
        
        return redisTemplate.delete(key)
            .then()
            .doOnSuccess(unused -> logger.debug("Successfully invalidated cached orders for customer: {}", customerId))
            .doOnError(error -> logger.warn("Failed to invalidate cached orders for customer: {} - {}", 
                customerId, error.getMessage()))
            .onErrorResume(error -> {
                logger.warn("Redis unavailable, continuing without cache invalidation for customer: {}", customerId);
                return Mono.empty(); // Graceful degradation
            });
    }
    
    /**
     * Check if Redis is available
     * 
     * @return true if Redis is available
     */
    @NonNull
    public Mono<Boolean> isAvailable() {
        return redisTemplate.execute(connection -> connection.ping())
            .map(response -> "PONG".equals(response))
            .doOnNext(available -> logger.debug("Redis availability: {}", available))
            .onErrorReturn(false)
            .next();
    }
    
    /**
     * Clear all cached data for this service
     * 
     * @return completion signal
     */
    @NonNull
    public Mono<Void> clearAll() {
        logger.info("Clearing all cached data for order service");
        
        return redisTemplate.keys(CACHE_PREFIX + "*")
            .flatMap(redisTemplate::delete)
            .then()
            .doOnSuccess(unused -> logger.info("Successfully cleared all cached data"))
            .doOnError(error -> logger.error("Failed to clear cached data", error));
    }
    
    /**
     * Get cache statistics
     * 
     * @return cache statistics
     */
    @NonNull
    public Mono<CacheStatistics> getStatistics() {
        return redisTemplate.keys(CACHE_PREFIX + "*")
            .count()
            .map(totalKeys -> new CacheStatistics(totalKeys, isAvailable().block()))
            .doOnNext(stats -> logger.debug("Cache statistics: {}", stats));
    }
    
    /**
     * Generate order cache key
     * 
     * @param orderId order identifier
     * @return cache key
     */
    private String getOrderKey(OrderId orderId) {
        return ORDER_KEY_PREFIX + orderId.toString();
    }
    
    /**
     * Generate customer orders cache key
     * 
     * @param customerId customer identifier
     * @return cache key
     */
    private String getCustomerOrdersKey(CustomerId customerId) {
        return CUSTOMER_ORDERS_KEY_PREFIX + customerId.toString();
    }
    
    /**
     * Serialize order to JSON
     * 
     * @param order order to serialize
     * @return JSON string
     */
    @NonNull
    private Mono<String> serializeOrder(@NonNull Order order) {
        return Mono.fromCallable(() -> {
            try {
                return objectMapper.writeValueAsString(order);
            } catch (JsonProcessingException e) {
                throw new CacheSerializationException("Failed to serialize order: " + order.getOrderId(), e);
            }
        });
    }
    
    /**
     * Deserialize order from JSON
     * 
     * @param orderJson JSON string
     * @return order object
     */
    @NonNull
    private Mono<Order> deserializeOrder(@NonNull String orderJson) {
        return Mono.fromCallable(() -> {
            try {
                return objectMapper.readValue(orderJson, Order.class);
            } catch (JsonProcessingException e) {
                throw new CacheSerializationException("Failed to deserialize order", e);
            }
        });
    }
    
    /**
     * Serialize order list to JSON
     * 
     * @param orders list of orders
     * @return JSON string
     */
    @NonNull
    private Mono<String> serializeOrderList(@NonNull List<Order> orders) {
        return Mono.fromCallable(() -> {
            try {
                return objectMapper.writeValueAsString(orders);
            } catch (JsonProcessingException e) {
                throw new CacheSerializationException("Failed to serialize order list", e);
            }
        });
    }
    
    /**
     * Deserialize order list from JSON
     * 
     * @param ordersJson JSON string
     * @return flux of orders
     */
    @NonNull
    private Flux<Order> deserializeOrderList(@NonNull String ordersJson) {
        return Mono.fromCallable(() -> {
            try {
                Order[] orders = objectMapper.readValue(ordersJson, Order[].class);
                return List.of(orders);
            } catch (JsonProcessingException e) {
                throw new CacheSerializationException("Failed to deserialize order list", e);
            }
        }).flatMapMany(Flux::fromIterable);
    }
    
    /**
     * Cache Statistics
     */
    public static class CacheStatistics {
        private final long totalKeys;
        private final boolean available;
        
        public CacheStatistics(long totalKeys, boolean available) {
            this.totalKeys = totalKeys;
            this.available = available;
        }
        
        public long getTotalKeys() { return totalKeys; }
        public boolean isAvailable() { return available; }
        
        @Override
        public String toString() {
            return String.format("CacheStatistics{totalKeys=%d, available=%s}", totalKeys, available);
        }
    }
    
    /**
     * Exception for cache serialization failures
     */
    public static class CacheSerializationException extends RuntimeException {
        public CacheSerializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}