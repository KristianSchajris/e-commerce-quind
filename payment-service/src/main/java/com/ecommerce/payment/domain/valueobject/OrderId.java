package com.ecommerce.payment.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Order ID Value Object
 * 
 * Immutable value object representing an order identifier in the payment context.
 * Used to link payments to orders across service boundaries.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, no identity, equality based on value
 * - Factory Method: Static factory methods for creation
 */
public record OrderId(UUID value) {
    
    /**
     * Constructor with validation
     * Ensures OrderId cannot be created with null value
     */
    public OrderId {
        Objects.requireNonNull(value, "Order ID cannot be null");
    }
    
    /**
     * Factory method to create OrderId from string
     * 
     * @param id string representation of UUID
     * @return OrderId instance
     * @throws IllegalArgumentException if string is not valid UUID
     */
    public static OrderId of(String id) {
        Objects.requireNonNull(id, "Order ID string cannot be null");
        try {
            return new OrderId(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Order ID format: " + id, e);
        }
    }
    
    /**
     * Factory method to create OrderId from UUID
     * 
     * @param uuid UUID value
     * @return OrderId instance
     */
    public static OrderId of(UUID uuid) {
        return new OrderId(uuid);
    }
    
    /**
     * Get string representation of the OrderId
     * 
     * @return UUID as string
     */
    @Override
    public String toString() {
        return value.toString();
    }
}