package com.ecommerce.notification.domain.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Recipient Info Value Object
 * 
 * Immutable value object representing notification recipient information.
 * Contains customer details and contact information for delivery.
 * Migrated from UUID to Long customer IDs for improved performance.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, equality based on value
 * - Factory Method: Static factory methods for creation
 * 
 * Business Rules:
 * - Customer ID must be positive Long value
 * - Email must be valid format
 * - Phone number must be valid format (optional)
 */
public record RecipientInfo(
    Long customerId,
    String email,
    String phoneNumber,
    String firstName,
    String lastName,
    String preferredLanguage
) {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[1-9]\\d{1,14}$" // E.164 format
    );
    
    /**
     * Constructor with validation
     * Ensures RecipientInfo cannot be created with invalid values
     */
    public RecipientInfo {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Objects.requireNonNull(email, "Email cannot be null");
        Objects.requireNonNull(firstName, "First name cannot be null");
        Objects.requireNonNull(lastName, "Last name cannot be null");
        
        validateCustomerId(customerId);
        validateEmail(email);
        validateName(firstName, "First name");
        validateName(lastName, "Last name");
        
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            validatePhoneNumber(phoneNumber);
        }
        
        // Set default language if not provided
        if (preferredLanguage == null || preferredLanguage.trim().isEmpty()) {
            preferredLanguage = "en";
        }
    }
    
    /**
     * Factory method to create RecipientInfo with required fields
     * 
     * @param customerId customer identifier (Long)
     * @param email email address
     * @param firstName first name
     * @param lastName last name
     * @return RecipientInfo instance
     */
    public static RecipientInfo of(Long customerId, String email, String firstName, String lastName) {
        return new RecipientInfo(customerId, email, null, firstName, lastName, "en");
    }
    
    /**
     * Factory method to create RecipientInfo with all fields
     * 
     * @param customerId customer identifier (Long)
     * @param email email address
     * @param phoneNumber phone number (optional)
     * @param firstName first name
     * @param lastName last name
     * @param preferredLanguage preferred language code
     * @return RecipientInfo instance
     */
    public static RecipientInfo of(Long customerId, String email, String phoneNumber, 
                                  String firstName, String lastName, String preferredLanguage) {
        return new RecipientInfo(customerId, email, phoneNumber, firstName, lastName, preferredLanguage);
    }
    
    /**
     * Factory method to create RecipientInfo from string customer ID
     * 
     * @param customerIdStr customer identifier as string
     * @param email email address
     * @param firstName first name
     * @param lastName last name
     * @return RecipientInfo instance
     * @throws IllegalArgumentException if customer ID string is invalid
     */
    public static RecipientInfo of(String customerIdStr, String email, String firstName, String lastName) {
        Long customerId = parseCustomerId(customerIdStr);
        return new RecipientInfo(customerId, email, null, firstName, lastName, "en");
    }
    
    /**
     * Factory method to create RecipientInfo from string customer ID with all fields
     * 
     * @param customerIdStr customer identifier as string
     * @param email email address
     * @param phoneNumber phone number (optional)
     * @param firstName first name
     * @param lastName last name
     * @param preferredLanguage preferred language code
     * @return RecipientInfo instance
     * @throws IllegalArgumentException if customer ID string is invalid
     */
    public static RecipientInfo of(String customerIdStr, String email, String phoneNumber, 
                                  String firstName, String lastName, String preferredLanguage) {
        Long customerId = parseCustomerId(customerIdStr);
        return new RecipientInfo(customerId, email, phoneNumber, firstName, lastName, preferredLanguage);
    }
    
    /**
     * Get full name of the recipient
     * 
     * @return full name (first + last)
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Check if recipient has phone number
     * 
     * @return true if phone number is provided
     */
    public boolean hasPhoneNumber() {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }
    
    /**
     * Check if recipient supports SMS delivery
     * 
     * @return true if SMS delivery is possible
     */
    public boolean supportsSmsDelivery() {
        return hasPhoneNumber();
    }
    
    /**
     * Check if recipient supports email delivery
     * 
     * @return true if email delivery is possible (always true as email is required)
     */
    public boolean supportsEmailDelivery() {
        return true; // Email is always required
    }
    
    /**
     * Get preferred language code
     * 
     * @return language code (e.g., "en", "es", "fr")
     */
    public String getPreferredLanguage() {
        return preferredLanguage != null ? preferredLanguage : "en";
    }
    
    /**
     * Create a copy with updated phone number
     * 
     * @param newPhoneNumber new phone number
     * @return new RecipientInfo instance
     */
    public RecipientInfo withPhoneNumber(String newPhoneNumber) {
        return new RecipientInfo(customerId, email, newPhoneNumber, firstName, lastName, preferredLanguage);
    }
    
    /**
     * Create a copy with updated preferred language
     * 
     * @param newLanguage new preferred language
     * @return new RecipientInfo instance
     */
    public RecipientInfo withPreferredLanguage(String newLanguage) {
        return new RecipientInfo(customerId, email, phoneNumber, firstName, lastName, newLanguage);
    }
    
    /**
     * Validate email format
     * 
     * @param email email to validate
     * @throws IllegalArgumentException if email is invalid
     */
    private void validateEmail(String email) {
        if (email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
    }
    
    /**
     * Validate phone number format
     * 
     * @param phoneNumber phone number to validate
     * @throws IllegalArgumentException if phone number is invalid
     */
    private void validatePhoneNumber(String phoneNumber) {
        if (!PHONE_PATTERN.matcher(phoneNumber.trim()).matches()) {
            throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber);
        }
    }
    
    /**
     * Validate customer ID
     * 
     * @param customerId customer ID to validate
     * @throws IllegalArgumentException if customer ID is invalid
     */
    private void validateCustomerId(Long customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive: " + customerId);
        }
    }
    
    /**
     * Parse customer ID from string
     * 
     * @param customerIdStr customer ID string
     * @return parsed Long customer ID
     * @throws IllegalArgumentException if string format is invalid
     */
    private static Long parseCustomerId(String customerIdStr) {
        Objects.requireNonNull(customerIdStr, "Customer ID string cannot be null");
        try {
            Long customerId = Long.parseLong(customerIdStr.trim());
            if (customerId <= 0) {
                throw new IllegalArgumentException("Customer ID must be positive: " + customerId);
            }
            return customerId;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid customer ID format: " + customerIdStr, e);
        }
    }
    
    /**
     * Validate name field
     * 
     * @param name name to validate
     * @param fieldName field name for error message
     * @throws IllegalArgumentException if name is invalid
     */
    private void validateName(String name, String fieldName) {
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        
        if (name.trim().length() > 50) {
            throw new IllegalArgumentException(fieldName + " cannot exceed 50 characters");
        }
    }
    
    /**
     * String representation of recipient info
     */
    @Override
    public String toString() {
        return String.format("RecipientInfo{customerId=%s, email='%s', name='%s'}",
            customerId, email, getFullName());
    }
}