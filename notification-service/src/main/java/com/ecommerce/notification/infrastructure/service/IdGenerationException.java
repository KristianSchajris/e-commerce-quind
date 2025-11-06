package com.ecommerce.notification.infrastructure.service;

/**
 * ID Generation Exception
 * 
 * Exception thrown when ID generation operations fail.
 * Provides specific error handling for sequence generation failures.
 * 
 * Infrastructure Layer:
 * - Exception handling
 * - ID generation error scenarios
 */
public class IdGenerationException extends RuntimeException {
    
    public IdGenerationException(String message) {
        super(message);
    }
    
    public IdGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public IdGenerationException(Throwable cause) {
        super(cause);
    }
}