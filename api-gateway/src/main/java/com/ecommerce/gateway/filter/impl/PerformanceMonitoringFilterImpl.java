package com.ecommerce.gateway.filter.impl;

import com.ecommerce.gateway.base.AbstractGatewayFilter;
import com.ecommerce.gateway.base.MetricsCollector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Performance Monitoring Filter Implementation
 * 
 * Monitors request performance and logs metrics.
 * Tracks request duration and identifies slow requests.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractGatewayFilter template
 * - Observer Pattern: Observes request performance
 * 
 * Benefits:
 * - Request performance monitoring
 * - Slow request identification
 * - Performance metrics collection
 */
@Component
public class PerformanceMonitoringFilterImpl extends AbstractGatewayFilter {
    
    private static final String START_TIME_ATTRIBUTE = "startTime";
    private static final String TARGET_SERVICE_ATTRIBUTE = "targetService";
    private static final int FILTER_ORDER = -50; // Execute after correlation ID filter
    
    // Performance thresholds
    private static final long SLOW_REQUEST_THRESHOLD_MS = 5000; // 5 seconds
    private static final long WARNING_REQUEST_THRESHOLD_MS = 2000; // 2 seconds
    
    @Autowired(required = false)
    private MetricsCollector metricsCollector;
    
    @Override
    protected Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Record start time
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME_ATTRIBUTE, startTime);
        
        // Determine target service
        String targetService = determineTargetService(request);
        exchange.getAttributes().put(TARGET_SERVICE_ATTRIBUTE, targetService);
        
        // Record request metrics
        if (metricsCollector != null) {
            metricsCollector.recordRequest(targetService, request.getMethod().name(), request.getPath().value());
        }
        
        return chain.filter(exchange)
            .doOnSuccess(unused -> recordSuccessMetrics(exchange))
            .doOnError(error -> recordErrorMetrics(exchange, error))
            .doOnCancel(() -> recordCancelMetrics(exchange));
    }
    
    @Override
    public String getFilterName() {
        return "PerformanceMonitoringFilter";
    }
    
    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
    
    /**
     * Record metrics for successful requests
     * 
     * @param exchange server web exchange
     */
    private void recordSuccessMetrics(ServerWebExchange exchange) {
        long duration = calculateDuration(exchange);
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String targetService = (String) exchange.getAttributes().get(TARGET_SERVICE_ATTRIBUTE);
        String correlationId = extractCorrelationId(request);
        
        // Record response metrics
        var statusCode = response.getStatusCode();
        if (metricsCollector != null && statusCode != null) {
            metricsCollector.recordResponse(targetService, statusCode.value(), duration);
        }
        
        // Log based on performance thresholds
        String statusCodeStr = statusCode != null ? statusCode.toString() : "unknown";
        if (duration > SLOW_REQUEST_THRESHOLD_MS) {
            logger.warn("SLOW REQUEST: {} {} took {}ms | Status: {} | Service: {} | Correlation-ID: {}", 
                request.getMethod(), 
                request.getPath().value(), 
                duration, 
                statusCodeStr,
                targetService,
                correlationId);
        } else if (duration > WARNING_REQUEST_THRESHOLD_MS) {
            logger.warn("SLOW REQUEST WARNING: {} {} took {}ms | Status: {} | Service: {} | Correlation-ID: {}", 
                request.getMethod(), 
                request.getPath().value(), 
                duration, 
                statusCodeStr,
                targetService,
                correlationId);
        } else {
            logger.debug("Request performance: {} {} took {}ms | Status: {} | Service: {} | Correlation-ID: {}", 
                request.getMethod(), 
                request.getPath().value(), 
                duration, 
                statusCodeStr,
                targetService,
                correlationId);
        }
    }
    
    /**
     * Record metrics for failed requests
     * 
     * @param exchange server web exchange
     * @param error the error that occurred
     */
    private void recordErrorMetrics(ServerWebExchange exchange, Throwable error) {
        long duration = calculateDuration(exchange);
        ServerHttpRequest request = exchange.getRequest();
        String targetService = (String) exchange.getAttributes().get(TARGET_SERVICE_ATTRIBUTE);
        String correlationId = extractCorrelationId(request);
        
        // Record error metrics
        if (metricsCollector != null) {
            metricsCollector.recordError(targetService, error.getClass().getSimpleName());
        }
        
        logger.error("Request failed: {} {} after {}ms | Service: {} | Correlation-ID: {} | Error: {}", 
            request.getMethod(), 
            request.getPath().value(), 
            duration, 
            targetService,
            correlationId,
            error.getMessage(), error);
    }
    
    /**
     * Record metrics for cancelled requests
     * 
     * @param exchange server web exchange
     */
    private void recordCancelMetrics(ServerWebExchange exchange) {
        long duration = calculateDuration(exchange);
        ServerHttpRequest request = exchange.getRequest();
        String targetService = (String) exchange.getAttributes().get(TARGET_SERVICE_ATTRIBUTE);
        String correlationId = extractCorrelationId(request);
        
        // Record cancellation as error
        if (metricsCollector != null) {
            metricsCollector.recordError(targetService, "RequestCancelled");
        }
        
        logger.warn("Request cancelled: {} {} after {}ms | Service: {} | Correlation-ID: {}", 
            request.getMethod(), 
            request.getPath().value(), 
            duration, 
            targetService,
            correlationId);
    }
    
    /**
     * Calculate request duration
     * 
     * @param exchange server web exchange
     * @return duration in milliseconds
     */
    private long calculateDuration(ServerWebExchange exchange) {
        Long startTime = exchange.getAttribute(START_TIME_ATTRIBUTE);
        return startTime != null ? System.currentTimeMillis() - startTime : -1;
    }
    
    /**
     * Determine target service from request path
     * 
     * @param request HTTP request
     * @return target service name
     */
    private String determineTargetService(ServerHttpRequest request) {
        String path = request.getPath().value();
        
        if (path.startsWith("/api/v1/orders")) {
            return "order-service";
        } else if (path.startsWith("/api/v1/payments")) {
            return "payment-service";
        } else if (path.startsWith("/api/v1/notifications")) {
            return "notification-service";
        } else {
            return "unknown";
        }
    }
    
    /**
     * This filter should be applied to all API requests
     */
    @Override
    protected boolean shouldApplyFilter(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        
        // Apply to API requests only
        return path.startsWith("/api/") || path.startsWith("/health");
    }
}