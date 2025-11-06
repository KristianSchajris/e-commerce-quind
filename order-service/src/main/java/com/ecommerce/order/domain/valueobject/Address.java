package com.ecommerce.order.domain.valueobject;

import java.util.Objects;

/**
 * Address Value Object
 * 
 * Immutable value object representing a shipping or billing address.
 * Follows Clean Code principles with proper validation and encapsulation.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, equality based on value
 * - Builder Pattern: For flexible construction
 */
public record Address(
    String street,
    String city,
    String country,
    String postalCode
) {
    
    /**
     * Constructor with validation
     * Ensures Address cannot be created with invalid values
     */
    public Address {
        Objects.requireNonNull(street, "Street cannot be null");
        Objects.requireNonNull(city, "City cannot be null");
        Objects.requireNonNull(country, "Country cannot be null");
        Objects.requireNonNull(postalCode, "Postal code cannot be null");
        
        if (street.trim().isEmpty()) {
            throw new IllegalArgumentException("Street cannot be empty");
        }
        if (city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be empty");
        }
        if (country.trim().isEmpty()) {
            throw new IllegalArgumentException("Country cannot be empty");
        }
        if (postalCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Postal code cannot be empty");
        }
        
        // Normalize values
        street = street.trim();
        city = city.trim();
        country = country.trim().toUpperCase();
        postalCode = postalCode.trim();
    }
    
    /**
     * Builder for flexible Address construction
     * 
     * @return new AddressBuilder instance
     */
    public static AddressBuilder builder() {
        return new AddressBuilder();
    }
    
    /**
     * Factory method for common address creation
     * 
     * @param street street address
     * @param city city name
     * @param country country name
     * @param postalCode postal code
     * @return Address instance
     */
    public static Address of(String street, String city, String country, String postalCode) {
        return new Address(street, city, country, postalCode);
    }
    
    /**
     * Get formatted address string
     * 
     * @return formatted address
     */
    public String getFormattedAddress() {
        return String.format("%s, %s, %s %s", street, city, country, postalCode);
    }
    
    /**
     * Check if address is in the same country
     * 
     * @param other address to compare
     * @return true if same country
     */
    public boolean isSameCountry(Address other) {
        Objects.requireNonNull(other, "Address cannot be null");
        return this.country.equals(other.country);
    }
    
    /**
     * Check if address is in the same city
     * 
     * @param other address to compare
     * @return true if same city and country
     */
    public boolean isSameCity(Address other) {
        Objects.requireNonNull(other, "Address cannot be null");
        return this.city.equalsIgnoreCase(other.city) && isSameCountry(other);
    }
    
    /**
     * Builder class for Address construction
     * Implements Builder Pattern for flexible object creation
     */
    public static class AddressBuilder {
        private String street;
        private String city;
        private String country;
        private String postalCode;
        
        private AddressBuilder() {}
        
        public AddressBuilder street(String street) {
            this.street = street;
            return this;
        }
        
        public AddressBuilder city(String city) {
            this.city = city;
            return this;
        }
        
        public AddressBuilder country(String country) {
            this.country = country;
            return this;
        }
        
        public AddressBuilder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }
        
        /**
         * Build Address instance with validation
         * 
         * @return Address instance
         * @throws IllegalArgumentException if required fields are missing
         */
        public Address build() {
            return new Address(street, city, country, postalCode);
        }
    }
    
    /**
     * String representation of Address
     * 
     * @return formatted address string
     */
    @Override
    public String toString() {
        return getFormattedAddress();
    }
}