package com.ecommerce.payment.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Payment ID Value Object
 * 
 * Immutable value object representing a unique payment identifier.
 * Follows Clean Code principles with descriptive naming and single responsibility.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, no identity, equality based on value
 * - Factory Method: Static factory methods for creation
 */
public record PaymentId(UUID value) {
    
    /**
     * Constructor with validation
     * Ensures PaymentId cannot be created with null value
     */
    public PaymentId {
        Objects.requireNonNull(value, "Payment ID cannot be null");
    }
    
    /**
     * Factory method to generate a new unique PaymentId
     * 
     * @return new PaymentId with generated UUID
     */
    public static PaymentId generate() {
        return new PaymentId(UUID.randomUUID());
    }
    
    /**
     * Factory method to create PaymentId from string
     * 
     * @param id string representation of UUID
     * @return PaymentId instance
     * @throws IllegalArgumentException if string is not valid UUID
     */
    public static PaymentId of(String id) {
        Objects.requireNonNull(id, "Payment ID string cannot be null");
        try {
            return new PaymentId(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Payment ID format: " + id, e);
        }
    }
    
    /**
     * Factory method to create PaymentId from UUID
     * 
     * @param uuid UUID value
     * @return PaymentId instance
     */
    public static PaymentId of(UUID uuid) {
        return new PaymentId(uuid);
    }
    
    /**
     * Get string representation of the PaymentId
     * 
     * @return UUID as string
     */
    @Override
    public String toString() {
        return value.toString();
    }
}