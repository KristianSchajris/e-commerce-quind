package com.ecommerce.order.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Domain event fired when a new order is created
 */
public class OrderCreatedEvent extends DomainEvent {
    
    private final String customerId;
    private final List<OrderItemData> items;
    private final BigDecimal totalAmount;
    private final String shippingAddress;
    private final String billingAddress;
    
    public OrderCreatedEvent(String orderId, String customerId, List<OrderItemData> items, 
                           BigDecimal totalAmount, String shippingAddress, String billingAddress,
                           String correlationId, String userId, Long version) {
        super(orderId, correlationId, userId, version);
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    // Constructor for deserialization
    @JsonCreator
    public OrderCreatedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("correlationId") String correlationId,
            @JsonProperty("userId") String userId,
            @JsonProperty("version") Long version,
            @JsonProperty("customerId") String customerId,
            @JsonProperty("items") List<OrderItemData> items,
            @JsonProperty("totalAmount") BigDecimal totalAmount,
            @JsonProperty("shippingAddress") String shippingAddress,
            @JsonProperty("billingAddress") String billingAddress) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.customerId = customerId;
        this.items = items != null ? List.copyOf(items) : List.of();
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public List<OrderItemData> getItems() {
        return items;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public String getBillingAddress() {
        return billingAddress;
    }
    
    /**
     * Data class for order items in events
     */
    public static class OrderItemData {
        private final String productId;
        private final String productName;
        private final int quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal totalPrice;
        
        @JsonCreator
        public OrderItemData(
                @JsonProperty("productId") String productId,
                @JsonProperty("productName") String productName,
                @JsonProperty("quantity") int quantity,
                @JsonProperty("unitPrice") BigDecimal unitPrice,
                @JsonProperty("totalPrice") BigDecimal totalPrice) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalPrice = totalPrice;
        }
        
        public String getProductId() { return productId; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
    }
}