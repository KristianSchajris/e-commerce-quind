package com.ecommerce.order.domain.valueobject;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Order ID Value Object
 * 
 * Immutable value object representing a unique order identifier.
 * Now uses Long instead of UUID for ID representation.
 */
public record OrderId(Long value) {

    /**
     * Constructor with validation
     * Ensures OrderId cannot be created with null value
     */
    public OrderId {
        Objects.requireNonNull(value, "Order ID cannot be null");
    }

    /**
     * Factory method to generate a new unique OrderId
     * 
     * @return new OrderId with generated positive Long
     */
    public static OrderId generate() {
        long random = Math.abs(ThreadLocalRandom.current().nextLong());
        return new OrderId(random);
    }

    /**
     * Factory method to create OrderId from string
     * 
     * @param id string representation of a number
     * @return OrderId instance
     * @throws IllegalArgumentException if string is not a valid number
     */
    public static OrderId of(String id) {
        Objects.requireNonNull(id, "Order ID string cannot be null");
        try {
            return new OrderId(Long.parseLong(id));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid Order ID format: " + id, e);
        }
    }

    /**
     * Factory method to create OrderId from Long
     * 
     * @param id Long value
     * @return OrderId instance
     */
    public static OrderId of(Long id) {
        return new OrderId(id);
    }

    /**
     * Get string representation of the OrderId
     * 
     * @return Long as string
     */
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}