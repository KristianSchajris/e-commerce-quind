package com.ecommerce.order.domain.entity;

import com.ecommerce.order.domain.valueobject.Money;

import java.util.Objects;

/**
 * Order Item Entity
 * 
 * Entity representing an individual item within an order.
 * Contains product information, quantity, and pricing details.
 * 
 * Design Patterns Applied:
 * - Entity Pattern: Has identity and mutable state
 * - Value Object Pattern: Uses Money for pricing
 * - Factory Method Pattern: Static factory methods for creation
 * 
 * Business Rules:
 * - Quantity must be positive
 * - Unit price must be positive
 * - Total price must equal unit price * quantity
 * - Product name cannot be empty
 */
public class OrderItem {
    
    private final Long productId;
    private final String productName;
    private int quantity;
    private final Money unitPrice;
    
    /**
     * Private constructor for OrderItem
     * Use factory methods for creation
     * 
     * @param productId unique product identifier
     * @param productName product name
     * @param quantity item quantity
     * @param unitPrice price per unit
     */
    private OrderItem(Long productId, String productName, int quantity, Money unitPrice) {
        this.productId = Objects.requireNonNull(productId, "Product ID cannot be null");
        this.productName = validateProductName(productName);
        this.quantity = validateQuantity(quantity);
        this.unitPrice = Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        
        if (!unitPrice.isPositive()) {
            throw new IllegalArgumentException("Unit price must be positive: " + unitPrice);
        }
    }
    
    /**
     * Factory method to create OrderItem
     * 
     * @param productId product identifier
     * @param productName product name
     * @param quantity item quantity
     * @param unitPrice price per unit
     * @return OrderItem instance
     */
    public static OrderItem of(Long productId, String productName, int quantity, Money unitPrice) {
        return new OrderItem(productId, productName, quantity, unitPrice);
    }
    
    /**
     * Update quantity of the order item
     * Validates that new quantity is positive
     * 
     * @param newQuantity new quantity value
     * @throws IllegalArgumentException if quantity is not positive
     */
    public void updateQuantity(int newQuantity) {
        this.quantity = validateQuantity(newQuantity);
    }
    
    /**
     * Calculate total price for this order item
     * 
     * @return total price (unit price * quantity)
     */
    public Money getTotalPrice() {
        return unitPrice.multiply(quantity);
    }
    
    /**
     * Get product identifier
     * 
     * @return product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Get product name
     * 
     * @return product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Get item quantity
     * 
     * @return quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Get unit price
     * 
     * @return unit price
     */
    public Money getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Check if this item is for the same product
     * 
     * @param otherProductId product ID to compare
     * @return true if same product
     */
    public boolean isForProduct(Long otherProductId) {
        return this.productId.equals(otherProductId);
    }
    
    /**
     * Create a copy of this order item with updated quantity
     * 
     * @param newQuantity new quantity
     * @return new OrderItem instance
     */
    public OrderItem withQuantity(int newQuantity) {
        return new OrderItem(this.productId, this.productName, newQuantity, this.unitPrice);
    }
    
    /**
     * Validate product name
     * 
     * @param productName name to validate
     * @return validated product name
     * @throws IllegalArgumentException if name is null or empty
     */
    private String validateProductName(String productName) {
        Objects.requireNonNull(productName, "Product name cannot be null");
        String trimmed = productName.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        return trimmed;
    }
    
    /**
     * Validate quantity
     * 
     * @param quantity quantity to validate
     * @return validated quantity
     * @throws IllegalArgumentException if quantity is not positive
     */
    private int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        return quantity;
    }
    
    /**
     * Equality based on product ID (same product in same order)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OrderItem orderItem = (OrderItem) obj;
        return Objects.equals(productId, orderItem.productId);
    }
    
    /**
     * Hash code based on product ID
     */
    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }
    
    /**
     * String representation of order item
     */
    @Override
    public String toString() {
        return String.format("OrderItem{productId=%s, productName='%s', quantity=%d, unitPrice=%s, totalPrice=%s}",
            productId, productName, quantity, unitPrice, getTotalPrice());
    }
}