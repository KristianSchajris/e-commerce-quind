package com.ecommerce.gateway.base;

import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * Service Health Checker Interface
 * 
 * Defines contract for checking health of downstream microservices.
 * Provides standardized health checking across all services.
 * 
 * Design Patterns Applied:
 * - Health Check Pattern: Monitors service availability
 * - Strategy Pattern: Different health check strategies
 * - Observer Pattern: Observes service health status
 * 
 * Benefits:
 * - Standardizes health checking behavior
 * - Enables service-specific health logic
 * - Facilitates health aggregation
 * - Improves system observability
 */
public interface ServiceHealthChecker {
    
    /**
     * Check the health of the service
     * 
     * @return health status information
     */
    Mono<Map<String, Object>> checkHealth();
    
    /**
     * Get the name of the service being checked
     * 
     * @return service name
     */
    String getServiceName();
    
    /**
     * Get the health check URL for the service
     * 
     * @return health check URL
     */
    String getHealthUrl();
    
    /**
     * Get the timeout for health check requests
     * 
     * @return timeout duration
     */
    Duration getTimeout();
    
    /**
     * Get the interval between health checks
     * 
     * @return check interval
     */
    default Duration getCheckInterval() {
        return Duration.ofSeconds(30);
    }
    
    /**
     * Determine if the service is considered healthy based on response
     * 
     * @param healthResponse health check response
     * @return true if service is healthy
     */
    default boolean isHealthy(Map<String, Object> healthResponse) {
        if (healthResponse == null) {
            return false;
        }
        
        Object status = healthResponse.get("status");
        return "UP".equals(status) || "HEALTHY".equals(status);
    }
    
    /**
     * Get the priority of this health checker
     * Higher priority checkers are executed first
     * 
     * @return priority (lower values = higher priority)
     */
    default int getPriority() {
        return 100;
    }
    
    /**
     * Determine if this health checker should be included in aggregated health
     * 
     * @return true if should be included in overall health status
     */
    default boolean includeInAggregatedHealth() {
        return true;
    }
    
    /**
     * Get additional health check headers
     * 
     * @return headers to include in health check request
     */
    default Map<String, String> getHealthCheckHeaders() {
        return Map.of(
            "User-Agent", "API-Gateway-Health-Checker",
            "Accept", "application/json"
        );
    }
    
    /**
     * Handle health check failure
     * 
     * @param error the error that occurred
     * @return fallback health status
     */
    default Map<String, Object> handleHealthCheckFailure(Throwable error) {
        return Map.of(
            "service", getServiceName(),
            "status", "DOWN",
            "error", error.getMessage(),
            "errorType", error.getClass().getSimpleName(),
            "url", getHealthUrl(),
            "timestamp", java.time.Instant.now().toString()
        );
    }
}