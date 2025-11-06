package com.ecommerce.order.application.command;

import com.ecommerce.order.domain.valueobject.Address;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.Money;

import java.util.List;
import java.util.Objects;
 

/**
 * Create Order Command
 * 
 * Command for creating a new order in the system.
 * Part of CQRS pattern implementation.
 * 
 * Design Patterns Applied:
 * - Command Pattern: Encapsulates order creation request
 * - Value Object Pattern: Immutable command with validation
 * 
 * CQRS:
 * - Write side command for order creation
 * - Contains all necessary data for order creation
 */
public record CreateOrderCommand(
    CustomerId customerId,
    List<CreateOrderItemCommand> items,
    Address shippingAddress,
    String paymentMethod,
    String correlationId
) {
    
    /**
     * Constructor with validation
     */
    public CreateOrderCommand {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Objects.requireNonNull(items, "Items cannot be null");
        Objects.requireNonNull(shippingAddress, "Shipping address cannot be null");
        Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        if (paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        
        if (correlationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Correlation ID cannot be empty");
        }
        
        // Validate all items
        items.forEach(item -> {
            if (item == null) {
                throw new IllegalArgumentException("Order item cannot be null");
            }
        });
    }
    
    /**
     * Factory method for creating command
     * 
     * @param customerId customer identifier
     * @param items order items
     * @param shippingAddress shipping address
     * @param paymentMethod payment method
     * @param correlationId correlation ID
     * @return CreateOrderCommand instance
     */
    public static CreateOrderCommand of(
            CustomerId customerId,
            List<CreateOrderItemCommand> items,
            Address shippingAddress,
            String paymentMethod,
            String correlationId) {
        return new CreateOrderCommand(customerId, items, shippingAddress, paymentMethod, correlationId);
    }
    
    /**
     * Get total number of items
     * 
     * @return total item count
     */
    public int getTotalItemCount() {
        return items.stream()
            .mapToInt(CreateOrderItemCommand::quantity)
            .sum();
    }
    
    /**
     * Check if command contains a specific product
     * 
     * @param productId product ID to check
     * @return true if command contains the product
     */
    public boolean containsProduct(Long productId) {
        return items.stream()
            .anyMatch(item -> item.productId().equals(productId));
    }
    
    /**
     * Create Order Item Command
     * 
     * Nested command for individual order items.
     */
    public record CreateOrderItemCommand(
        Long productId,
        String productName,
        int quantity,
        Money unitPrice
    ) {
        
        /**
         * Constructor with validation
         */
        public CreateOrderItemCommand {
            Objects.requireNonNull(productId, "Product ID cannot be null");
            Objects.requireNonNull(productName, "Product name cannot be null");
            Objects.requireNonNull(unitPrice, "Unit price cannot be null");
            
            if (productName.trim().isEmpty()) {
                throw new IllegalArgumentException("Product name cannot be empty");
            }
            
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be positive: " + quantity);
            }
            
            if (!unitPrice.isPositive()) {
                throw new IllegalArgumentException("Unit price must be positive: " + unitPrice);
            }
        }
        
        /**
         * Factory method for creating item command
         * 
         * @param productId product identifier
         * @param productName product name
         * @param quantity item quantity
         * @param unitPrice unit price
         * @return CreateOrderItemCommand instance
         */
        public static CreateOrderItemCommand of(Long productId, String productName, int quantity, Money unitPrice) {
            return new CreateOrderItemCommand(productId, productName, quantity, unitPrice);
        }
        
        /**
         * Calculate total price for this item
         * 
         * @return total price (unit price * quantity)
         */
        public Money getTotalPrice() {
            return unitPrice.multiply(quantity);
        }
    }
}