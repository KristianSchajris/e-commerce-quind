package com.ecommerce.gateway.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Abstract Gateway Filter
 * 
 * Base implementation for all gateway filters providing common functionality.
 * Implements Template Method pattern for consistent filter behavior.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Defines filter execution template
 * - Chain of Responsibility: Part of filter chain
 * - Strategy Pattern: Concrete filters implement specific strategies
 * 
 * Benefits:
 * - Reduces code duplication
 * - Ensures consistent behavior
 * - Simplifies filter implementation
 * - Centralizes common functionality
 */
public abstract class AbstractGatewayFilter implements GatewayFilter {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";
    
    /**
     * Template method for filter execution
     * Provides common pre/post processing with specific filter logic
     */
    @Override
    public final Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Check if filter should be applied
        if (!shouldFilter(exchange)) {
            logger.debug("Filter {} skipped for request: {} {}", 
                getFilterName(), 
                exchange.getRequest().getMethod(), 
                exchange.getRequest().getURI());
            return chain.filter(exchange);
        }
        
        // Set up MDC for logging
        String correlationId = extractCorrelationId(exchange.getRequest());
        if (correlationId != null) {
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        }
        
        try {
            logFilterExecution(exchange, "started");
            
            // Execute specific filter logic
            return doFilter(exchange, chain)
                .doOnSuccess(unused -> {
                    logFilterExecution(exchange, "completed");
                })
                .doOnError(error -> {
                    logFilterExecution(exchange, "failed: " + error.getMessage());
                    logger.error("Filter {} failed for request: {} {} | Error: {}", 
                        getFilterName(), 
                        exchange.getRequest().getMethod(), 
                        exchange.getRequest().getURI(),
                        error.getMessage(), error);
                })
                .doFinally(signalType -> {
                    // Clean up MDC
                    MDC.remove(CORRELATION_ID_MDC_KEY);
                });
                
        } catch (Exception e) {
            logFilterExecution(exchange, "exception: " + e.getMessage());
            logger.error("Filter {} threw exception for request: {} {}", 
                getFilterName(), 
                exchange.getRequest().getMethod(), 
                exchange.getRequest().getURI(), e);
            MDC.remove(CORRELATION_ID_MDC_KEY);
            throw e;
        }
    }
    
    /**
     * Specific filter logic to be implemented by concrete filters
     * 
     * @param exchange server web exchange
     * @param chain gateway filter chain
     * @return filter result
     */
    protected abstract Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain);
    
    /**
     * Default implementation for shouldFilter
     * Skips health check and internal requests
     */
    @Override
    public boolean shouldFilter(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Skip health check requests
        if (isHealthCheckRequest(request)) {
            return false;
        }
        
        // Apply additional filter-specific logic
        return shouldApplyFilter(exchange);
    }
    
    /**
     * Filter-specific logic for determining if filter should be applied
     * Override this method for custom filtering logic
     * 
     * @param exchange server web exchange
     * @return true if filter should be applied
     */
    protected boolean shouldApplyFilter(ServerWebExchange exchange) {
        return true;
    }
    
    /**
     * Default implementation for extracting correlation ID
     */
    @Override
    public String extractCorrelationId(ServerHttpRequest request) {
        return request.getHeaders().getFirst(CORRELATION_ID_HEADER);
    }
    
    /**
     * Default implementation for extracting client IP
     */
    @Override
    public String getClientIp(ServerHttpRequest request) {
        // Check for X-Forwarded-For header
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        // Check for X-Real-IP header
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        // Fall back to remote address
        var remoteAddress = request.getRemoteAddress();
        if (remoteAddress != null && remoteAddress.getAddress() != null) {
            return remoteAddress.getAddress().getHostAddress();
        }
        
        return "unknown";
    }
    
    /**
     * Default implementation for logging filter execution
     */
    @Override
    public void logFilterExecution(ServerWebExchange exchange, String action) {
        ServerHttpRequest request = exchange.getRequest();
        String correlationId = extractCorrelationId(request);
        
        logger.debug("Filter {} {}: {} {} | Correlation-ID: {} | Client-IP: {}", 
            getFilterName(),
            action,
            request.getMethod(), 
            request.getURI(),
            correlationId,
            getClientIp(request));
    }
    
    /**
     * Utility method to check if request path matches pattern
     * 
     * @param request HTTP request
     * @param pattern path pattern to match
     * @return true if path matches pattern
     */
    protected boolean pathMatches(ServerHttpRequest request, String pattern) {
        String path = request.getURI().getPath();
        return path.matches(pattern) || path.contains(pattern);
    }
    
    /**
     * Utility method to get request header with default value
     * 
     * @param request HTTP request
     * @param headerName header name
     * @param defaultValue default value if header not present
     * @return header value or default
     */
    @SuppressWarnings("null") // Header values are handled with proper null checks
    protected String getHeaderWithDefault(ServerHttpRequest request, String headerName, String defaultValue) {
        String value = request.getHeaders().getFirst(headerName);
        if (value == null) {
            return defaultValue;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? defaultValue : value;
    }
    
    /**
     * Utility method to check if request is from authenticated client
     * 
     * @param request HTTP request
     * @return true if request has authentication
     */
    protected boolean isAuthenticatedRequest(ServerHttpRequest request) {
        String authorization = request.getHeaders().getFirst("Authorization");
        String apiKey = request.getHeaders().getFirst("X-API-Key");
        
        return (
            authorization != null && !authorization.trim().isEmpty()) ||
            (apiKey != null && !apiKey.trim().isEmpty()
        );
    }
}