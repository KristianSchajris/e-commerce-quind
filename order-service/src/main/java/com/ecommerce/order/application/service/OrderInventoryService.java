package com.ecommerce.order.application.service;

import com.ecommerce.order.domain.valueobject.OrderId;
import reactor.core.publisher.Mono;

/**
 * Order Inventory Service
 *
 * Application-level service to validate inventory availability for an order.
 * This abstracts inventory checks so the saga can delegate to a single place.
 */
public interface OrderInventoryService {

    /**
     * Validate inventory for the given order.
     *
     * @param orderId the order identifier
     * @return Mono emitting true if inventory is sufficient, false otherwise
     */
    Mono<Boolean> validateInventory(OrderId orderId);
}