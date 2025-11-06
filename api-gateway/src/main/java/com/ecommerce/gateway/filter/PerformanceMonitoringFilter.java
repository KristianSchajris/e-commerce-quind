package com.ecommerce.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Performance Monitoring Filter
 * 
 * Global filter that monitors request performance and logs metrics.
 * Tracks request duration and identifies slow requests.
 * 
 * Design Patterns Applied:
 * - Observer Pattern: Observes request performance
 * - Chain of Responsibility Pattern: Part of Gateway filter chain
 * 
 * Observability:
 * - Request performance monitoring
 * - Slow request identification
 * - Performance metrics collection
 */
@Component
public class PerformanceMonitoringFilter implements GlobalFilter, Ordered {
    
    private static final Logger performanceLogger = LoggerFactory.getLogger("com.ecommerce.gateway.performance");
    
    private static final long SLOW_REQUEST_THRESHOLD_MS = 5000; // 5 seconds
    private static final long WARNING_REQUEST_THRESHOLD_MS = 2000; // 2 seconds
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        
        return chain.filter(exchange)
            .doOnSuccess(unused -> logPerformance(request, startTime, true, null))
            .doOnError(error -> logPerformance(request, startTime, false, error))
            .doOnCancel(() -> logPerformance(request, startTime, false, new RuntimeException("Request cancelled")));
    }
    
    @Override
    public int getOrder() {
        return -50; // Execute after correlation ID filter but before other filters
    }
    
    /**
     * Log request performance metrics
     * 
     * @param request HTTP request
     * @param startTime request start time
     * @param success whether request was successful
     * @param error error if request failed
     */
    private void logPerformance(ServerHttpRequest request, long startTime, boolean success, Throwable error) {
        long duration = System.currentTimeMillis() - startTime;
        String correlationId = MDC.get(CorrelationIdGatewayFilter.CORRELATION_ID_MDC_KEY);
        
        try {
            MDC.put("requestMethod", request.getMethod().name());
            MDC.put("requestPath", request.getPath().value());
            MDC.put("duration", String.valueOf(duration));
            MDC.put("success", String.valueOf(success));
            
            if (error != null) {
                MDC.put("errorType", error.getClass().getSimpleName());
                MDC.put("errorMessage", error.getMessage());
            }
            
            // Log based on performance thresholds
            if (duration > SLOW_REQUEST_THRESHOLD_MS) {
                performanceLogger.warn("SLOW REQUEST: {} {} took {}ms [correlationId={}] success={}", 
                    request.getMethod(), 
                    request.getPath().value(), 
                    duration, 
                    correlationId,
                    success);
            } else if (duration > WARNING_REQUEST_THRESHOLD_MS) {
                performanceLogger.warn("SLOW REQUEST WARNING: {} {} took {}ms [correlationId={}] success={}", 
                    request.getMethod(), 
                    request.getPath().value(), 
                    duration, 
                    correlationId,
                    success);
            } else {
                performanceLogger.info("Request performance: {} {} took {}ms [correlationId={}] success={}", 
                    request.getMethod(), 
                    request.getPath().value(), 
                    duration, 
                    correlationId,
                    success);
            }
            
            if (error != null) {
                performanceLogger.error("Request failed: {} {} after {}ms [correlationId={}]", 
                    request.getMethod(), 
                    request.getPath().value(), 
                    duration, 
                    correlationId, 
                    error);
            }
            
        } finally {
            // Clean up performance-specific MDC keys
            MDC.remove("requestMethod");
            MDC.remove("requestPath");
            MDC.remove("duration");
            MDC.remove("success");
            MDC.remove("errorType");
            MDC.remove("errorMessage");
        }
    }
}