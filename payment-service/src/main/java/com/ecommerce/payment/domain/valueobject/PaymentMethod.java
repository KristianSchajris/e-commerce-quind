package com.ecommerce.payment.domain.valueobject;

/**
 * Payment Method Value Object
 * 
 * Enumeration representing the supported payment methods in the system.
 * Encapsulates payment method specific behavior and validation.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable payment method representation
 * - Strategy Pattern: Different behavior per payment method
 */
public enum PaymentMethod {
    
    /**
     * Credit card payment
     */
    CREDIT_CARD("Credit Card", true, 3.0),
    
    /**
     * Debit card payment
     */
    DEBIT_CARD("Debit Card", true, 2.0),
    
    /**
     * Digital wallet payment (PayPal, Apple Pay, etc.)
     */
    DIGITAL_WALLET("Digital Wallet", false, 2.5),
    
    /**
     * Bank transfer payment
     */
    BANK_TRANSFER("Bank Transfer", false, 1.0);
    
    private final String displayName;
    private final boolean requiresCardDetails;
    private final double processingFeePercentage;
    
    PaymentMethod(String displayName, boolean requiresCardDetails, double processingFeePercentage) {
        this.displayName = displayName;
        this.requiresCardDetails = requiresCardDetails;
        this.processingFeePercentage = processingFeePercentage;
    }
    
    /**
     * Get display name for the payment method
     * 
     * @return human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if payment method requires card details
     * 
     * @return true if card details are required
     */
    public boolean requiresCardDetails() {
        return requiresCardDetails;
    }
    
    /**
     * Get processing fee percentage for this payment method
     * 
     * @return processing fee as percentage
     */
    public double getProcessingFeePercentage() {
        return processingFeePercentage;
    }
    
    /**
     * Check if payment method supports instant processing
     * 
     * @return true if instant processing is supported
     */
    public boolean supportsInstantProcessing() {
        return switch (this) {
            case CREDIT_CARD, DEBIT_CARD, DIGITAL_WALLET -> true;
            case BANK_TRANSFER -> false;
        };
    }
    
    /**
     * Get typical processing time in minutes
     * 
     * @return processing time in minutes
     */
    public int getTypicalProcessingTimeMinutes() {
        return switch (this) {
            case CREDIT_CARD, DEBIT_CARD -> 2;
            case DIGITAL_WALLET -> 1;
            case BANK_TRANSFER -> 1440; // 24 hours
        };
    }
    
    /**
     * Check if payment method requires additional verification
     * 
     * @return true if additional verification is needed
     */
    public boolean requiresAdditionalVerification() {
        return switch (this) {
            case CREDIT_CARD -> true; // 3D Secure
            case DEBIT_CARD, DIGITAL_WALLET, BANK_TRANSFER -> false;
        };
    }
    
    /**
     * Get maximum retry attempts for this payment method
     * 
     * @return maximum retry attempts
     */
    public int getMaxRetryAttempts() {
        return switch (this) {
            case CREDIT_CARD, DEBIT_CARD -> 3;
            case DIGITAL_WALLET -> 2;
            case BANK_TRANSFER -> 1;
        };
    }
    
    /**
     * Create PaymentMethod from string
     * 
     * @param method payment method string
     * @return PaymentMethod enum
     * @throws IllegalArgumentException if method is not supported
     */
    public static PaymentMethod fromString(String method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        try {
            return PaymentMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported payment method: " + method);
        }
    }
}