package com.ecommerce.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Request Logging Filter
 * 
 * Global filter that logs incoming requests and outgoing responses.
 * Provides observability and monitoring capabilities for the API Gateway.
 * 
 * Design Patterns Applied:
 * - Filter Pattern: Intercepts requests and responses for logging
 * - Observer Pattern: Observes request/response lifecycle
 * - Decorator Pattern: Adds logging functionality
 * 
 * Cross-Cutting Concerns:
 * - Request/response logging
 * - Performance monitoring
 * - Audit trail for API usage
 */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {
    
    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);
    
    private static final String START_TIME_ATTRIBUTE = "startTime";
    private static final int FILTER_ORDER = -50; // Execute after correlation ID filter
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Record start time
        exchange.getAttributes().put(START_TIME_ATTRIBUTE, Instant.now());
        
        // Log incoming request
        logIncomingRequest(request);
        
        return chain.filter(exchange)
            .then(Mono.fromRunnable(() -> logOutgoingResponse(exchange)));
    }
    
    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
    
    /**
     * Log incoming request details
     * 
     * @param request HTTP request
     */
    private void logIncomingRequest(ServerHttpRequest request) {
        String correlationId = request.getHeaders().getFirst("X-Correlation-ID");
        String userAgent = request.getHeaders().getFirst("User-Agent");
        String clientIp = getClientIp(request);
        
        logger.info("Incoming request: {} {} | Correlation-ID: {} | Client-IP: {} | User-Agent: {}", 
            request.getMethod(), 
            request.getURI(), 
            correlationId, 
            clientIp, 
            userAgent);
    }
    
    /**
     * Log outgoing response details
     * 
     * @param exchange server web exchange
     */
    private void logOutgoingResponse(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        
        String correlationId = request.getHeaders().getFirst("X-Correlation-ID");
        Instant startTime = exchange.getAttribute(START_TIME_ATTRIBUTE);
        long duration = startTime != null ? 
            Instant.now().toEpochMilli() - startTime.toEpochMilli() : -1;
        
        logger.info("Outgoing response: {} {} | Status: {} | Duration: {}ms | Correlation-ID: {}", 
            request.getMethod(), 
            request.getURI(), 
            response.getStatusCode(), 
            duration, 
            correlationId);
        
        // Log slow requests
        if (duration > 5000) { // 5 seconds
            logger.warn("Slow request detected: {} {} | Duration: {}ms | Correlation-ID: {}", 
                request.getMethod(), request.getURI(), duration, correlationId);
        }
    }
    
    /**
     * Extract client IP address from request
     * 
     * @param request HTTP request
     * @return client IP address
     */
    private String getClientIp(ServerHttpRequest request) {
        // Check for X-Forwarded-For header (common in load balancers)
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // X-Forwarded-For can contain multiple IPs, take the first one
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
}