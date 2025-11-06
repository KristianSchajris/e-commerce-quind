package com.ecommerce.order.infrastructure.persistence.adapter;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.port.OrderRepository;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.OrderId;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.mapper.OrderMapper;
import com.ecommerce.order.infrastructure.persistence.repository.R2dbcOrderEntityRepository;
import com.ecommerce.order.infrastructure.persistence.repository.R2dbcOrderItemEntityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * R2DBC Order Repository Adapter
 * 
 * Implements the OrderRepository port using R2DBC for reactive database access.
 * Provides concrete implementation of persistence operations.
 * 
 * Design Patterns Applied:
 * - Adapter Pattern: Adapts R2DBC repositories to domain port
 * - Repository Pattern: Encapsulates data access logic
 * - Reactive Pattern: Non-blocking database operations
 * 
 * Infrastructure Layer:
 * - Implements domain port (OrderRepository)
 * - Uses R2DBC for reactive database access
 * - Handles transaction management
 */
@Repository
@SuppressWarnings("null") // Suppress null warnings as values are validated and error handling is implemented
public class R2dbcOrderRepositoryAdapter implements OrderRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(R2dbcOrderRepositoryAdapter.class);
    
    private final R2dbcOrderEntityRepository orderEntityRepository;
    private final R2dbcOrderItemEntityRepository orderItemEntityRepository;
    private final OrderMapper orderMapper;
    
    /**
     * Constructor with dependency injection
     * 
     * @param orderEntityRepository order entity repository
     * @param orderItemEntityRepository order item entity repository
     * @param orderMapper order mapper
     */
    public R2dbcOrderRepositoryAdapter(
            R2dbcOrderEntityRepository orderEntityRepository,
            R2dbcOrderItemEntityRepository orderItemEntityRepository,
            OrderMapper orderMapper) {
        this.orderEntityRepository = Objects.requireNonNull(orderEntityRepository, "Order entity repository cannot be null");
        this.orderItemEntityRepository = Objects.requireNonNull(orderItemEntityRepository, "Order item entity repository cannot be null");
        this.orderMapper = Objects.requireNonNull(orderMapper, "Order mapper cannot be null");
    }
    
    @Override
    @Transactional
    @NonNull
    public Mono<Order> save(@NonNull Order order) {
        logger.debug("Saving order: {}", order.getOrderId());
        
        return saveOrderEntity(order)
            .flatMap(savedOrderEntity -> {
                Long persistedOrderId = Objects.requireNonNull(savedOrderEntity.getOrderId(), "Saved order ID cannot be null");
                return saveOrderItems(order, persistedOrderId)
                    .then(loadOrderWithItems(savedOrderEntity));
            })
            .doOnNext(savedOrder -> logger.debug("Successfully saved order: {}", savedOrder.getOrderId()))
            .doOnError(error -> logger.error("Failed to save order: {}", order.getOrderId(), error));
    }
    
    @Override
    @NonNull
    public Mono<Order> findById(@NonNull OrderId orderId) {
        logger.debug("Finding order by ID: {}", orderId);
        
        Long orderLong = Objects.requireNonNull(orderId.value(), "Order ID value cannot be null");
        
        return orderEntityRepository.findById(orderLong)
            .flatMap(orderEntity -> 
                orderItemEntityRepository.findByOrderId(orderLong)
                    .collectList()
                    .map(orderItems -> orderMapper.toDomain(orderEntity, orderItems))
            )
            .doOnNext(order -> logger.debug("Found order: {}", order.getOrderId()))
            .doOnError(error -> logger.error("Failed to find order: {}", orderId, error));
    }
    
    @Override
    @NonNull
    public Flux<Order> findByCustomerId(@NonNull CustomerId customerId) {
        logger.debug("Finding orders by customer ID: {}", customerId);
        
        Long customerLong = Objects.requireNonNull(customerId.value(), "Customer ID value cannot be null");
        
        return orderEntityRepository.findByCustomerId(customerLong)
            .flatMap(this::loadOrderWithItems)
            .doOnNext(order -> logger.debug("Found order for customer {}: {}", customerId, order.getOrderId()))
            .doOnError(error -> logger.error("Failed to find orders for customer: {}", customerId, error));
    }
    
    @Override
    @NonNull
    public Flux<Order> findByCustomerId(@NonNull CustomerId customerId, int page, int size) {
        logger.debug("Finding orders by customer ID: {} (page: {}, size: {})", customerId, page, size);
        
        Long customerLong = Objects.requireNonNull(customerId.value(), "Customer ID value cannot be null");
        Pageable pageable = PageRequest.of(page, size);
        
        return orderEntityRepository.findByCustomerId(customerLong, pageable)
            .flatMap(this::loadOrderWithItems)
            .doOnNext(order -> logger.debug("Found order for customer {}: {}", customerId, order.getOrderId()))
            .doOnError(error -> logger.error("Failed to find orders for customer: {} (page: {}, size: {})", 
                customerId, page, size, error));
    }
    
    @Override
    @NonNull
    public Mono<Boolean> existsById(@NonNull OrderId orderId) {
        logger.debug("Checking if order exists: {}", orderId);
        
        Long orderLong = Objects.requireNonNull(orderId.value(), "Order ID value cannot be null");
        
        return orderEntityRepository.existsById(orderLong)
            .doOnNext(exists -> logger.debug("Order {} exists: {}", orderId, exists))
            .doOnError(error -> logger.error("Failed to check if order exists: {}", orderId, error));
    }
    
    @Override
    @Transactional
    @NonNull
    public Mono<Void> deleteById(@NonNull OrderId orderId) {
        logger.debug("Deleting order: {}", orderId);
        
        Long orderLong = Objects.requireNonNull(orderId.value(), "Order ID value cannot be null");
        
        return orderItemEntityRepository.deleteByOrderId(orderLong)
            .then(orderEntityRepository.deleteById(orderLong))
            .doOnSuccess(unused -> logger.debug("Successfully deleted order: {}", orderId))
            .doOnError(error -> logger.error("Failed to delete order: {}", orderId, error));
    }
    
    @Override
    @NonNull
    public Mono<Long> countByCustomerId(@NonNull CustomerId customerId) {
        logger.debug("Counting orders for customer: {}", customerId);
        
        Long customerLong = Objects.requireNonNull(customerId.value(), "Customer ID value cannot be null");
        
        return orderEntityRepository.countByCustomerId(customerLong)
            .doOnNext(count -> logger.debug("Customer {} has {} orders", customerId, count))
            .doOnError(error -> logger.error("Failed to count orders for customer: {}", customerId, error));
    }
    
    @Override
    @NonNull
    public Flux<Order> findAll() {
        logger.debug("Finding all orders");
        
        return orderEntityRepository.findAll()
            .flatMap(this::loadOrderWithItems)
            .doOnNext(order -> logger.debug("Found order: {}", order.getOrderId()))
            .doOnError(error -> logger.error("Failed to find all orders", error));
    }
    
    @Override
    @NonNull
    public Flux<Order> findAll(int page, int size) {
        logger.debug("Finding all orders (page: {}, size: {})", page, size);
        
        // Note: This implementation doesn't use pagination yet as R2DBC repository doesn't support it directly
        // In a real implementation, you would need to use LIMIT and OFFSET in custom queries
        return orderEntityRepository.findAll()
            .skip((long) page * size)
            .take(size)
            .flatMap(this::loadOrderWithItems)
            .doOnNext(order -> logger.debug("Found order: {}", order.getOrderId()))
            .doOnError(error -> logger.error("Failed to find all orders (page: {}, size: {})", page, size, error));
    }
    
    @Override
    @NonNull
    public Mono<Long> count() {
        logger.debug("Counting all orders");
        
        return orderEntityRepository.count()
            .doOnNext(count -> logger.debug("Total orders count: {}", count))
            .doOnError(error -> logger.error("Failed to count all orders", error));
    }
    
    /**
     * Save order entity
     * 
     * @param order domain order
     * @return saved order entity
     */
    private Mono<OrderEntity> saveOrderEntity(Order order) {
        OrderEntity orderEntity = orderMapper.toEntity(order);
        return orderEntityRepository.save(orderEntity);
    }
    
    /**
     * Save order items
     * 
     * @param order domain order
     * @return completion signal
     */
    @NonNull
    private Mono<Void> saveOrderItems(@NonNull Order order, @NonNull Long persistedOrderId) {
        // First delete existing items, then save new ones using the persisted order ID
        return orderItemEntityRepository.deleteByOrderId(persistedOrderId)
            .then(Flux.fromIterable(order.getItems())
                .map(item -> orderMapper.toEntity(item, OrderId.of(persistedOrderId)))
                .flatMap(orderItemEntityRepository::save)
                .then());
    }
    
    /**
     * Load order with its items
     * 
     * @param orderEntity order entity
     * @return complete order domain object
     */
    @NonNull
    private Mono<Order> loadOrderWithItems(@NonNull OrderEntity orderEntity) {
        Long orderLong = Objects.requireNonNull(orderEntity.getOrderId(), "Order entity ID cannot be null");
        
        return orderItemEntityRepository.findByOrderId(orderLong)
            .collectList()
            .map(orderItems -> orderMapper.toDomain(orderEntity, orderItems));
    }
}