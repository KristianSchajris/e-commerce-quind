package com.ecommerce.order.infrastructure.persistence.mapper;

import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.valueobject.OrderStatus;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.lang.Long;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperReconstructTest {

    @Test
    void toDomain_ShouldReconstructWithoutGeneratingEvents_AndPreserveIdentifiers() {
        // Arrange persisted entity
        Long orderId = 100L;
        Long customerId = 200L;

        OrderEntity entity = new OrderEntity();
        entity.setOrderId(orderId);
        entity.setCustomerId(customerId);
        entity.setStatus(OrderStatus.CONFIRMED.name());
        entity.setShippingStreet("123 Main St");
        entity.setShippingCity("Metropolis");
        entity.setShippingState("CA");
        entity.setShippingPostalCode("90210");
        entity.setShippingCountry("US");
        entity.setCreatedAt(Instant.now().minusSeconds(3600));
        entity.setLastModifiedAt(Instant.now());
        entity.setVersion(3);

        // Arrange persisted items
        List<OrderItemEntity> items = new ArrayList<>();
        OrderItemEntity item = new OrderItemEntity();
        item.setId(1L);
        item.setOrderId(orderId);
        item.setProductId(300L);
        item.setProductName("Test Product");
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("10.50"));
        item.setCurrency("USD");
        items.add(item);

        OrderMapper mapper = new OrderMapper();

        // Act
        Order domainOrder = mapper.toDomain(entity, items);

        // Assert
        assertNotNull(domainOrder, "Mapped domain order should not be null");
        assertEquals(orderId, domainOrder.getOrderId().value(), "OrderId should match persisted value");
        assertEquals(customerId, domainOrder.getCustomerId().value(), "CustomerId should match persisted value");
        assertEquals(OrderStatus.CONFIRMED, domainOrder.getStatus(), "Status should be reconstructed from persisted value");
        assertEquals(1, domainOrder.getItems().size(), "Items should be reconstructed from persistence");
        assertFalse(domainOrder.hasUncommittedEvents(), "Reconstructed aggregate must not have uncommitted events");
        assertTrue(domainOrder.getVersion() >= 1, "Version should be set to persisted value or default to >= 1");
    }
}