package com.ecommerce.gateway.base;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;

/**
 * Gateway Filter Interface
 * 
 * Base interface for all gateway filters providing common functionality.
 * Extends Spring Cloud Gateway's GlobalFilter and Ordered interfaces.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Defines common filter structure
 * - Strategy Pattern: Different filter implementations
 * - Chain of Responsibility: Filter chain execution
 * 
 * Benefits:
 * - Standardizes filter behavior
 * - Facilitates testing and mocking
 * - Improves maintainability
 * - Enables consistent logging and monitoring
 */
public interface GatewayFilter extends GlobalFilter, Ordered {
    
    /**
     * Get the name of this filter for logging and monitoring
     * 
     * @return filter name
     */
    String getFilterName();
    
    /**
     * Determine if this filter should be applied to the given exchange
     * 
     * @param exchange server web exchange
     * @return true if filter should be applied
     */
    boolean shouldFilter(ServerWebExchange exchange);
    
    /**
     * Log filter execution for monitoring and debugging
     * 
     * @param exchange server web exchange
     * @param action action being performed (e.g., "started", "completed", "failed")
     */
    void logFilterExecution(ServerWebExchange exchange, String action);
    
    /**
     * Extract correlation ID from request headers
     * 
     * @param request HTTP request
     * @return correlation ID or null if not present
     */
    String extractCorrelationId(ServerHttpRequest request);
    
    /**
     * Extract client IP address from request
     * 
     * @param request HTTP request
     * @return client IP address
     */
    String getClientIp(ServerHttpRequest request);
    
    /**
     * Check if the request is a health check request
     * 
     * @param request HTTP request
     * @return true if health check request
     */
    default boolean isHealthCheckRequest(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return path.contains("/health") || 
               path.contains("/actuator") || 
               path.contains("/ping");
    }
    
    /**
     * Check if the request is an internal/admin request
     * 
     * @param request HTTP request
     * @return true if internal request
     */
    default boolean isInternalRequest(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return path.contains("/internal/") || 
               path.contains("/admin/") || 
               path.contains("/management/");
    }
    
    /**
     * Get filter execution priority
     * Higher priority filters execute earlier in the chain
     * 
     * @return filter priority (lower values = higher priority)
     */
    @Override
    default int getOrder() {
        return 0;
    }
}