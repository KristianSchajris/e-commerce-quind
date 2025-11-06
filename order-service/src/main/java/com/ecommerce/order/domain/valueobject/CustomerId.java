package com.ecommerce.order.domain.valueobject;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Customer ID Value Object
 * 
 * Immutable value object representing a unique customer identifier.
 * Now uses Long instead of UUID for ID representation.
 */
public record CustomerId(Long value) {

    /**
     * Constructor with validation
     * Ensures CustomerId cannot be created with null value
     */
    public CustomerId {
        Objects.requireNonNull(value, "Customer ID cannot be null");
    }

    /**
     * Factory method to generate a new unique CustomerId
     * 
     * @return new CustomerId with generated positive Long
     */
    public static CustomerId generate() {
        long random = Math.abs(ThreadLocalRandom.current().nextLong());
        return new CustomerId(random);
    }

    /**
     * Factory method to create CustomerId from string
     * 
     * @param id string representation of a number
     * @return CustomerId instance
     * @throws IllegalArgumentException if string is not a valid number
     */
    public static CustomerId of(String id) {
        Objects.requireNonNull(id, "Customer ID string cannot be null");
        try {
            return new CustomerId(Long.parseLong(id));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid Customer ID format: " + id, e);
        }
    }

    /**
     * Factory method to create CustomerId from Long
     * 
     * @param id Long value
     * @return CustomerId instance
     */
    public static CustomerId of(Long id) {
        return new CustomerId(id);
    }

    /**
     * Get string representation of the CustomerId
     * 
     * @return Long as string
     */
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}