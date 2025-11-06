package com.ecommerce.gateway.filter.impl;

import com.ecommerce.gateway.base.AbstractGatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Correlation ID Filter Implementation
 * 
 * Ensures every request has a correlation ID for distributed tracing.
 * Generates a new correlation ID if one is not present in the request headers.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractGatewayFilter template
 * - Decorator Pattern: Adds correlation ID functionality to requests
 * 
 * Benefits:
 * - Distributed tracing across microservices
 * - Request correlation for debugging
 * - End-to-end observability
 */
@Component
public class CorrelationIdFilterImpl extends AbstractGatewayFilter {
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final int FILTER_ORDER = -100; // Execute early in the filter chain
    
    @Override
    protected Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Extract or generate correlation ID
        String correlationId = extractOrGenerateCorrelationId(request);
        
        // Add correlation ID to request headers for downstream services
        ServerHttpRequest modifiedRequest = request.mutate()
            .header(CORRELATION_ID_HEADER, correlationId)
            .build();
        
        // Add correlation ID to response headers
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().add(CORRELATION_ID_HEADER, correlationId);
        
        // Create modified exchange
        ServerWebExchange modifiedExchange = exchange.mutate()
            .request(modifiedRequest)
            .build();
        
        logger.debug("Correlation ID {} applied to request: {} {}", 
            correlationId, request.getMethod(), request.getURI());
        
        return chain.filter(modifiedExchange);
    }
    
    @Override
    public String getFilterName() {
        return "CorrelationIdFilter";
    }
    
    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
    
    /**
     * Extract correlation ID from request headers or generate a new one
     * 
     * @param request HTTP request
     * @return correlation ID
     */
    private String extractOrGenerateCorrelationId(ServerHttpRequest request) {
        String correlationId = extractCorrelationId(request);
        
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
     * This filter should always be applied except for static resources
     */
    @Override
    protected boolean shouldApplyFilter(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        
        // Skip static resources
        return !path.matches(".*\\.(css|js|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$");
    }
}