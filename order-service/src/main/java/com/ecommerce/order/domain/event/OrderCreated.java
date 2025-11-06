package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.valueobject.Address;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.Money;
import com.ecommerce.order.domain.valueobject.OrderId;

import java.util.List;
import java.util.Objects;

/**
 * Order Created Domain Event
 * 
 * Event published when a new order is successfully created in the system.
 * Contains complete order information for downstream processing.
 * 
 * Design Patterns Applied:
 * - Domain Event Pattern: Represents significant business occurrence
 * - Value Object Pattern: Immutable event with complete payload
 * 
 * Event Sourcing:
 * - Can be used to reconstruct Order aggregate state
 * - Contains all necessary data for order creation
 */
public class OrderCreated extends DomainEvent {
    
    private final OrderId orderId;
    private final CustomerId customerId;
    private final List<OrderItemData> items;
    private final Money totalAmount;
    private final Address shippingAddress;
    
    /**
     * Constructor for OrderCreated event
     * 
     * @param orderId unique order identifier
     * @param customerId customer who created the order
     * @param items list of order items
     * @param totalAmount total order amount
     * @param shippingAddress shipping address
     * @param correlationId correlation ID for tracing
     * @param version event version
     */
    public OrderCreated(
            OrderId orderId,
            CustomerId customerId,
            List<OrderItemData> items,
            Money totalAmount,
            Address shippingAddress,
            String correlationId,
            int version) {
        super(orderId.toString(), correlationId, customerId.toString(), Long.valueOf(version));
        
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.customerId = Objects.requireNonNull(customerId, "Customer ID cannot be null");
        this.items = Objects.requireNonNull(items, "Items cannot be null");
        this.totalAmount = Objects.requireNonNull(totalAmount, "Total amount cannot be null");
        this.shippingAddress = Objects.requireNonNull(shippingAddress, "Shipping address cannot be null");
        
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        if (!totalAmount.isPositive()) {
            throw new IllegalArgumentException("Total amount must be positive");
        }
    }
    
    /**
     * Factory method for creating OrderCreated event
     * 
     * @param orderId order identifier
     * @param customerId customer identifier
     * @param items order items
     * @param totalAmount total amount
     * @param shippingAddress shipping address
     * @param correlationId correlation ID
     * @return OrderCreated event
     */
    public static OrderCreated of(
            OrderId orderId,
            CustomerId customerId,
            List<OrderItemData> items,
            Money totalAmount,
            Address shippingAddress,
            String correlationId) {
        return new OrderCreated(orderId, customerId, items, totalAmount, shippingAddress, correlationId, 1);
    }
    
    @Override
    public String getAggregateId() {
        return orderId.toString();
    }
    
    // Removed getAggregateType() as it's not part of the base DomainEvent interface
    
    /**
     * Get order identifier
     * 
     * @return order ID
     */
    public OrderId getOrderId() {
        return orderId;
    }
    
    /**
     * Get customer identifier
     * 
     * @return customer ID
     */
    public CustomerId getCustomerId() {
        return customerId;
    }
    
    /**
     * Get order items
     * 
     * @return immutable list of order items
     */
    public List<OrderItemData> getItems() {
        return List.copyOf(items);
    }
    
    /**
     * Get total order amount
     * 
     * @return total amount
     */
    public Money getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Get shipping address
     * 
     * @return shipping address
     */
    public Address getShippingAddress() {
        return shippingAddress;
    }
    
    /**
     * Get number of items in the order
     * 
     * @return item count
     */
    public int getItemCount() {
        return items.size();
    }
    
    /**
     * Order Item Data Value Object
     * 
     * Immutable data structure representing an order item within the event.
     * Contains all necessary information for order processing.
     */
    public record OrderItemData(
        Long productId,
        String productName,
        int quantity,
        Money unitPrice,
        Money totalPrice
    ) {
        
        /**
         * Constructor with validation
         */
        public OrderItemData {
            Objects.requireNonNull(productId, "Product ID cannot be null");
            Objects.requireNonNull(productName, "Product name cannot be null");
            Objects.requireNonNull(unitPrice, "Unit price cannot be null");
            Objects.requireNonNull(totalPrice, "Total price cannot be null");
            
            if (productName.trim().isEmpty()) {
                throw new IllegalArgumentException("Product name cannot be empty");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be positive");
            }
            if (!unitPrice.isPositive()) {
                throw new IllegalArgumentException("Unit price must be positive");
            }
            if (!totalPrice.isPositive()) {
                throw new IllegalArgumentException("Total price must be positive");
            }
            
            // Validate that total price equals unit price * quantity
            Money calculatedTotal = unitPrice.multiply(quantity);
            if (!totalPrice.equals(calculatedTotal)) {
                throw new IllegalArgumentException(
                    String.format("Total price %s does not match unit price %s * quantity %d = %s",
                        totalPrice, unitPrice, quantity, calculatedTotal)
                );
            }
        }
        
        /**
         * Factory method for creating OrderItemData
         * 
         * @param productId product identifier
         * @param productName product name
         * @param quantity item quantity
         * @param unitPrice price per unit
         * @return OrderItemData instance
         */
        public static OrderItemData of(Long productId, String productName, int quantity, Money unitPrice) {
            Money totalPrice = unitPrice.multiply(quantity);
            return new OrderItemData(productId, productName, quantity, unitPrice, totalPrice);
        }
    }
}