package com.ecommerce.notification.domain.service;

/**
 * Attempt ID Factory Domain Service
 * 
 * Domain service interface for generating unique attempt identifiers.
 * Abstracts the ID generation mechanism from the domain layer.
 * 
 * Domain Layer:
 * - Domain service interface
 * - ID generation abstraction
 * - Clean architecture compliance
 */
public interface AttemptIdFactory {
    
    /**
     * Generates a new unique attempt ID
     * 
     * @return new Long attempt ID
     */
    Long generate();
}