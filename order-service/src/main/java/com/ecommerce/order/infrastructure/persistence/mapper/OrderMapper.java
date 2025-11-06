package com.ecommerce.order.infrastructure.persistence.mapper;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.order.domain.valueobject.*;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Order Mapper
 * 
 * Maps between domain aggregates/entities and persistence entities.
 * Implements the Data Mapper pattern for clean separation.
 * 
 * Design Patterns Applied:
 * - Data Mapper Pattern: Separates domain and persistence models
 * - Mapper Pattern: Converts between different object representations
 * 
 * Infrastructure Layer:
 * - Part of persistence adapter implementation
 * - Handles conversion between domain and database models
 */
@Component
public class OrderMapper {
    
    /**
     * Convert domain Order aggregate to OrderEntity
     * 
     * @param order domain order aggregate
     * @return order entity for persistence
     */
    public OrderEntity toEntity(Order order) {
        if (order == null) {
            return null;
        }
        
        Address shippingAddress = order.getShippingAddress();
        Money totalAmount = order.getTotalAmount();
        
        Integer mappedVersion = (order.getVersion() == 1) ? null : order.getVersion();
        OrderEntity entity = new OrderEntity(
            order.getOrderId().value(),
            order.getCustomerId().value(),
            order.getStatus().name(),
            totalAmount.amount(),
            totalAmount.currency().getCurrencyCode(),
            shippingAddress.street(),
            shippingAddress.city(),
            null, // state field doesn't exist in Address
            shippingAddress.postalCode(),
            shippingAddress.country(),
            order.getCreatedAt(),
            order.getLastModifiedAt(),
            mappedVersion
        );
        if (mappedVersion == null) {
            entity.markNew();
        }
        return entity;
    }
    
    /**
     * Convert OrderEntity to domain Order aggregate
     * 
     * @param orderEntity order entity from persistence
     * @param orderItems list of order item entities
     * @return domain order aggregate
     */
    public Order toDomain(OrderEntity orderEntity, List<OrderItemEntity> orderItems) {
        if (orderEntity == null) {
            return null;
        }
        
        // Convert order items
        List<OrderItem> domainItems = orderItems.stream()
            .map(this::toDomainItem)
            .collect(Collectors.toList());
        
        // Create value objects
        OrderId orderId = OrderId.of(orderEntity.getOrderId());
        CustomerId customerId = CustomerId.of(orderEntity.getCustomerId());
        OrderStatus status = OrderStatus.valueOf(orderEntity.getStatus());
        
        Address shippingAddress = Address.of(
            orderEntity.getShippingStreet(),
            orderEntity.getShippingCity(),
            orderEntity.getShippingCountry(),
            orderEntity.getShippingPostalCode()
        );
        
        // Reconstruct domain aggregate from persisted state (no event generation)
        return Order.reconstruct(
            orderId,
            customerId,
            domainItems,
            shippingAddress,
            status,
            orderEntity.getCreatedAt(),
            orderEntity.getLastModifiedAt(),
            orderEntity.getVersion() != null ? orderEntity.getVersion() : 1
        );
    }
    
    /**
     * Convert domain OrderItem to OrderItemEntity
     * 
     * @param orderItem domain order item
     * @param orderId order identifier
     * @return order item entity for persistence
     */
    public OrderItemEntity toEntity(OrderItem orderItem, OrderId orderId) {
        if (orderItem == null) {
            return null;
        }
        
        Money unitPrice = orderItem.getUnitPrice();
        
        return new OrderItemEntity(
            orderId.value(),
            orderItem.getProductId(),
            orderItem.getProductName(),
            orderItem.getQuantity(),
            unitPrice.amount(),
            unitPrice.currency().getCurrencyCode()
        );
    }
    
    /**
     * Convert OrderItemEntity to domain OrderItem
     * 
     * @param itemEntity order item entity from persistence
     * @return domain order item
     */
    public OrderItem toDomainItem(OrderItemEntity itemEntity) {
        if (itemEntity == null) {
            return null;
        }
        
        Money unitPrice = Money.of(
            itemEntity.getUnitPrice(),
            Currency.getInstance(itemEntity.getCurrency())
        );
        
        return OrderItem.of(
            itemEntity.getProductId(),
            itemEntity.getProductName(),
            itemEntity.getQuantity(),
            unitPrice
        );
    }
    
    // Reconstruction helper removed: using Order.reconstruct from domain aggregate
}