package com.ecommerce.order.infrastructure.service;

import com.ecommerce.order.application.service.OrderInventoryService;
import com.ecommerce.order.domain.valueobject.OrderId;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import com.ecommerce.order.infrastructure.persistence.repository.R2dbcOrderItemEntityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.lang.Long;

/**
 * Simple implementation of OrderInventoryService using order_items table.
 *
 * Validates inventory by checking that each item's quantity does not exceed a
 * predefined threshold (simulated business rule). In a real system, this would
 * call an external Inventory Service to reserve stock.
 */
@Service
public class SimpleOrderInventoryService implements OrderInventoryService {

    private static final Logger logger = LoggerFactory.getLogger(SimpleOrderInventoryService.class);
    private static final int MAX_ALLOWED_QUANTITY_PER_ITEM = 100;

    private final R2dbcOrderItemEntityRepository orderItemRepository;

    public SimpleOrderInventoryService(R2dbcOrderItemEntityRepository orderItemRepository) {
        this.orderItemRepository = Objects.requireNonNull(orderItemRepository, "Order item repository cannot be null");
    }

    @Override
    public Mono<Boolean> validateInventory(OrderId orderId) {
        Long orderLong = Objects.requireNonNull(orderId.value(), "Order ID value cannot be null");
        logger.debug("Validating inventory using order_items for order: {}", orderLong);

        return orderItemRepository.findByOrderId(orderLong)
            .map(OrderItemEntity::getQuantity)
            .all(quantity -> quantity != null && quantity <= MAX_ALLOWED_QUANTITY_PER_ITEM)
            .defaultIfEmpty(true)
            .doOnNext(valid -> logger.debug("Inventory validation result for order {}: {}", orderLong, valid))
            .onErrorResume(error -> {
                logger.error("Inventory validation failed for order {}", orderLong, error);
                return Mono.just(false);
            });
    }
}