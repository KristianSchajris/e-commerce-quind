package com.ecommerce.gateway.base;

import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Fallback Handler Interface
 * 
 * Defines contract for handling service fallbacks when microservices are unavailable.
 * Implements Circuit Breaker pattern for graceful degradation.
 * 
 * Design Patterns Applied:
 * - Circuit Breaker Pattern: Handles service unavailability
 * - Fallback Pattern: Provides alternative responses
 * - Strategy Pattern: Different fallback strategies
 * 
 * Benefits:
 * - Standardizes fallback behavior
 * - Enables different fallback strategies
 * - Improves system resilience
 * - Facilitates testing of error scenarios
 */
public interface FallbackHandler {
    
    /**
     * Handle fallback for a specific service
     * 
     * @param serviceName name of the unavailable service
     * @param correlationId request correlation ID
     * @param error the error that triggered the fallback
     * @return fallback response
     */
    Mono<ResponseEntity<Map<String, Object>>> handleFallback(
        String serviceName, 
        String correlationId, 
        Throwable error
    );
    
    /**
     * Create a standardized fallback response
     * 
     * @param serviceName name of the unavailable service
     * @param correlationId request correlation ID
     * @param message custom error message
     * @return fallback response map
     */
    Map<String, Object> createFallbackResponse(
        String serviceName, 
        String correlationId, 
        String message
    );
    
    /**
     * Create a fallback response with additional details
     * 
     * @param serviceName name of the unavailable service
     * @param correlationId request correlation ID
     * @param message custom error message
     * @param statusCode HTTP status code
     * @param additionalInfo additional information to include
     * @return fallback response map
     */
    Map<String, Object> createFallbackResponse(
        String serviceName, 
        String correlationId, 
        String message,
        int statusCode,
        Map<String, Object> additionalInfo
    );
    
    /**
     * Determine if fallback should be applied for the given error
     * 
     * @param error the error that occurred
     * @return true if fallback should be applied
     */
    default boolean shouldApplyFallback(Throwable error) {
        // Apply fallback for most errors except authentication/authorization
        return !(error instanceof SecurityException);
    }
    
    /**
     * Get the service name this handler is responsible for
     * 
     * @return service name or null for generic handler
     */
    default String getServiceName() {
        return null; // Generic handler by default
    }
    
    /**
     * Get retry advice for the client
     * 
     * @param error the error that occurred
     * @return retry after seconds, or null if no retry advice
     */
    default Integer getRetryAfterSeconds(Throwable error) {
        // Default retry after 60 seconds for service unavailable
        return 60;
    }
}