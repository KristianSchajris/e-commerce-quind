package com.ecommerce.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Correlation ID Gateway Filter
 * 
 * Global filter that ensures all requests have a correlation ID for distributed tracing.
 * Extracts existing correlation ID from headers or generates a new one.
 * 
 * Design Patterns Applied:
 * - Chain of Responsibility Pattern: Part of Gateway filter chain
 * - Decorator Pattern: Decorates requests with correlation ID
 * 
 * Observability:
 * - Distributed tracing across all microservices
 * - Request correlation for debugging
 * - End-to-end observability
 */
@Component
public class CorrelationIdGatewayFilter implements GlobalFilter, Ordered {
    
    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdGatewayFilter.class);
    
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Extract or generate correlation ID
        String correlationId = extractOrGenerateCorrelationId(request);
        
        // Add correlation ID to request headers for downstream services
        ServerHttpRequest mutatedRequest = request.mutate()
            .header(CORRELATION_ID_HEADER, correlationId)
            .build();
        
        // Add correlation ID to response headers
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().add(CORRELATION_ID_HEADER, correlationId);
        
        // Create mutated exchange
        ServerWebExchange mutatedExchange = exchange.mutate()
            .request(mutatedRequest)
            .build();
        
        // Set MDC for logging
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        
        // Log request with correlation ID
        logRequest(mutatedRequest, correlationId);
        
        return chain.filter(mutatedExchange)
            .doOnSuccess(unused -> logResponse(response, correlationId, "SUCCESS"))
            .doOnError(error -> logResponse(response, correlationId, "ERROR: " + error.getMessage()))
            .doFinally(signalType -> {
                // Clean up MDC
                MDC.remove(CORRELATION_ID_MDC_KEY);
            });
    }
    
    @Override
    public int getOrder() {
        return -100; // Execute early in the filter chain
    }
    
    /**
     * Extract correlation ID from request headers or generate a new one
     * 
     * @param request HTTP request
     * @return correlation ID
     */
    private String extractOrGenerateCorrelationId(ServerHttpRequest request) {
        String correlationId = request.getHeaders().getFirst(CORRELATION_ID_HEADER);
        
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = generateCorrelationId();
            logger.debug("Generated new correlation ID: {}", correlationId);
        } else {
            logger.debug("Using existing correlation ID: {}", correlationId);
        }
        
        return correlationId;
    }
    
    /**
     * Generate a new correlation ID
     * 
     * @return new correlation ID
     */
    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Log incoming request with correlation ID
     * 
     * @param request HTTP request
     * @param correlationId correlation ID
     */
    private void logRequest(ServerHttpRequest request, String correlationId) {
        Logger requestLogger = LoggerFactory.getLogger("com.ecommerce.gateway.request");
        
        try {
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            MDC.put("requestMethod", request.getMethod().name());
            MDC.put("requestPath", request.getPath().value());
            MDC.put("requestQuery", request.getURI().getQuery());
            MDC.put("remoteAddress", getRemoteAddress(request));
            MDC.put("userAgent", request.getHeaders().getFirst("User-Agent"));
            
            requestLogger.info("Incoming request: {} {} [correlationId={}]", 
                request.getMethod(), 
                request.getURI(), 
                correlationId);
                
        } finally {
            // Keep correlation ID but remove other request-specific MDC keys
            MDC.remove("requestMethod");
            MDC.remove("requestPath");
            MDC.remove("requestQuery");
            MDC.remove("remoteAddress");
            MDC.remove("userAgent");
        }
    }
    
    /**
     * Log outgoing response with correlation ID
     * 
     * @param response HTTP response
     * @param correlationId correlation ID
     * @param status response status
     */
    private void logResponse(ServerHttpResponse response, String correlationId, String status) {
        Logger requestLogger = LoggerFactory.getLogger("com.ecommerce.gateway.request");
        
        try {
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            MDC.put("responseStatus", String.valueOf(response.getStatusCode()));
            MDC.put("responseHeaders", response.getHeaders().toString());
            
            requestLogger.info("Outgoing response: {} [correlationId={}]", 
                status, 
                correlationId);
                
        } finally {
            MDC.remove("responseStatus");
            MDC.remove("responseHeaders");
        }
    }
    
    /**
     * Get remote address from request
     * 
     * @param request HTTP request
     * @return remote address
     */
    private String getRemoteAddress(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        try {
            var remoteAddress = request.getRemoteAddress();
            if (remoteAddress != null && remoteAddress.getAddress() != null) {
                return remoteAddress.getAddress().getHostAddress();
            }
        } catch (Exception e) {
            logger.debug("Error getting remote address: {}", e.getMessage());
        }
        return "unknown";
    }
}