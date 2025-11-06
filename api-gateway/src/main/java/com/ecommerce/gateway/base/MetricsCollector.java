package com.ecommerce.gateway.base;

import java.util.Map;

/**
 * Metrics Collector Interface
 * 
 * Defines contract for collecting and exposing gateway metrics.
 * Provides standardized metrics collection across all gateway components.
 * 
 * Design Patterns Applied:
 * - Observer Pattern: Observes gateway operations for metrics
 * - Strategy Pattern: Different metrics collection strategies
 * - Facade Pattern: Simplifies metrics collection interface
 * 
 * Benefits:
 * - Standardizes metrics collection
 * - Enables different metrics backends
 * - Facilitates monitoring and alerting
 * - Improves system observability
 */
public interface MetricsCollector {
    
    /**
     * Record an incoming request
     * 
     * @param serviceName target service name
     * @param method HTTP method
     * @param path request path
     */
    void recordRequest(String serviceName, String method, String path);
    
    /**
     * Record a response
     * 
     * @param serviceName target service name
     * @param statusCode HTTP status code
     * @param duration request duration in milliseconds
     */
    void recordResponse(String serviceName, int statusCode, long duration);
    
    /**
     * Record an error
     * 
     * @param serviceName target service name
     * @param errorType type of error
     */
    void recordError(String serviceName, String errorType);
    
    /**
     * Record a circuit breaker event
     * 
     * @param serviceName target service name
     * @param event circuit breaker event (OPEN, CLOSE, HALF_OPEN)
     */
    void recordCircuitBreakerEvent(String serviceName, String event);
    
    /**
     * Record a rate limiting event
     * 
     * @param clientId client identifier
     * @param path request path
     * @param action rate limiting action (ALLOWED, REJECTED)
     */
    void recordRateLimitEvent(String clientId, String path, String action);
    
    /**
     * Record cache operation
     * 
     * @param operation cache operation (HIT, MISS, PUT, EVICT)
     * @param key cache key
     */
    void recordCacheOperation(String operation, String key);
    
    /**
     * Record authentication event
     * 
     * @param result authentication result (SUCCESS, FAILURE)
     * @param reason failure reason if applicable
     */
    void recordAuthenticationEvent(String result, String reason);
    
    /**
     * Get current metrics summary
     * 
     * @return metrics summary map
     */
    Map<String, Object> getMetricsSummary();
    
    /**
     * Get metrics for a specific service
     * 
     * @param serviceName service name
     * @return service-specific metrics
     */
    Map<String, Object> getServiceMetrics(String serviceName);
    
    /**
     * Get error metrics
     * 
     * @return error metrics summary
     */
    Map<String, Object> getErrorMetrics();
    
    /**
     * Get performance metrics
     * 
     * @return performance metrics summary
     */
    Map<String, Object> getPerformanceMetrics();
    
    /**
     * Reset all metrics (useful for testing)
     */
    void resetMetrics();
    
    /**
     * Check if metrics collection is enabled
     * 
     * @return true if metrics collection is enabled
     */
    default boolean isMetricsEnabled() {
        return true;
    }
    
    /**
     * Get metrics collection interval
     * 
     * @return collection interval in seconds
     */
    default int getCollectionIntervalSeconds() {
        return 60;
    }
}