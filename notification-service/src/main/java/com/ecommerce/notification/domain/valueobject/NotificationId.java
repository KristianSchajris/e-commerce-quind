package com.ecommerce.notification.domain.valueobject;

import java.util.Objects;

/**
 * Notification ID Value Object
 * 
 * Immutable value object representing a unique notification identifier using Long integers.
 * Migrated from UUID to Long for improved performance and database efficiency.
 * Follows Clean Code principles with descriptive naming and single responsibility.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, no identity, equality based on value
 * - Factory Method: Static factory methods for creation
 */
public record NotificationId(Long value) {
    
    /**
     * Constructor with validation
     * Ensures NotificationId cannot be created with null or invalid value
     */
    public NotificationId {
        Objects.requireNonNull(value, "Notification ID cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("Notification ID must be positive: " + value);
        }
    }
    
    /**
     * Factory method to create NotificationId from Long value
     * 
     * @param id Long value for notification ID
     * @return NotificationId instance
     * @throws IllegalArgumentException if value is null or non-positive
     */
    public static NotificationId of(Long id) {
        return new NotificationId(id);
    }
    
    /**
     * Factory method to create NotificationId from string representation
     * 
     * @param id string representation of Long ID
     * @return NotificationId instance
     * @throws IllegalArgumentException if string is not valid Long or is non-positive
     */
    public static NotificationId of(String id) {
        Objects.requireNonNull(id, "Notification ID string cannot be null");
        try {
            Long longValue = Long.parseLong(id.trim());
            return new NotificationId(longValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid Notification ID format: " + id, e);
        }
    }
    
    /**
     * Factory method to create NotificationId from integer value
     * 
     * @param id integer value for notification ID
     * @return NotificationId instance
     * @throws IllegalArgumentException if value is non-positive
     */
    public static NotificationId of(int id) {
        return new NotificationId((long) id);
    }
    
    /**
     * Get string representation of the NotificationId
     * 
     * @return Long value as string
     */
    @Override
    public String toString() {
        return value.toString();
    }
    
    /**
     * Get the Long value of this NotificationId
     * 
     * @return Long value
     */
    public Long getValue() {
        return value;
    }
    
    /**
     * Compare this NotificationId with another for ordering
     * 
     * @param other NotificationId to compare with
     * @return negative, zero, or positive as this ID is less than, equal to, or greater than the other
     */
    public int compareTo(NotificationId other) {
        Objects.requireNonNull(other, "Cannot compare with null NotificationId");
        return this.value.compareTo(other.value);
    }
}