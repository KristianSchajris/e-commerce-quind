package com.ecommerce.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Correlation ID Filter
 * 
 * Global filter that ensures every request has a correlation ID for tracing.
 * Generates a new correlation ID if one is not present in the request headers.
 * 
 * Design Patterns Applied:
 * - Filter Pattern: Intercepts and modifies requests/responses
 * - Chain of Responsibility: Part of the filter chain
 * - Decorator Pattern: Adds correlation ID functionality
 * 
 * Cross-Cutting Concerns:
 * - Request tracing across microservices
 * - Observability and debugging support
 * - Distributed transaction tracking
 */
@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {
    
    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final int FILTER_ORDER = -100; // Execute early in the filter chain
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Check if correlation ID already exists
        String correlationId = request.getHeaders().getFirst(CORRELATION_ID_HEADER);
        
        if (correlationId == null || correlationId.trim().isEmpty()) {
            // Generate new correlation ID
            correlationId = generateCorrelationId();
            logger.debug("Generated new correlation ID: {} for request: {} {}", 
                correlationId, request.getMethod(), request.getURI());
        } else {
            logger.debug("Using existing correlation ID: {} for request: {} {}", 
                correlationId, request.getMethod(), request.getURI());
        }
        
        // Add correlation ID to request headers
        ServerHttpRequest modifiedRequest = request.mutate()
            .header(CORRELATION_ID_HEADER, correlationId)
            .build();
        
        // Add correlation ID to response headers
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);
        
        // Continue with modified exchange
        ServerWebExchange modifiedExchange = exchange.mutate()
            .request(modifiedRequest)
            .build();
        
        return chain.filter(modifiedExchange);
    }
    
    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
    
    /**
     * Generate a new correlation ID
     * 
     * @return unique correlation ID
     */
    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}