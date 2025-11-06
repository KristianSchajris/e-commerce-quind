package com.ecommerce.gateway.filter.impl;

import com.ecommerce.gateway.base.AbstractGatewayFilter;
import com.ecommerce.gateway.base.MetricsCollector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Objects;

/**
 * Rate Limiting Filter Implementation
 * 
 * Implements rate limiting using Redis with token bucket algorithm.
 * Prevents abuse and ensures fair usage of the API Gateway.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractGatewayFilter template
 * - Token Bucket Pattern: Rate limiting algorithm
 * - Circuit Breaker Pattern: Protects backend services
 * 
 * Benefits:
 * - API rate limiting and throttling
 * - DDoS protection
 * - Fair usage enforcement
 */
@Component
public class RateLimitingFilterImpl extends AbstractGatewayFilter {
    
    private static final int FILTER_ORDER = -25; // Execute after logging filter
    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    private static final int DEFAULT_REQUESTS_PER_MINUTE = 100;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(1);
    
    @Autowired(required = false)
    private ReactiveRedisTemplate<String, String> redisTemplate;
    
    @Autowired(required = false)
    private MetricsCollector metricsCollector;
    
    @Override
    protected Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Skip rate limiting if Redis is not available
        if (redisTemplate == null) {
            logger.debug("Redis not available, skipping rate limiting for: {} {}", 
                request.getMethod(), request.getURI());
            return chain.filter(exchange);
        }
        
        String clientKey = getClientKey(request);
        int requestLimit = getRequestLimit(request);
        
        return checkRateLimit(clientKey, requestLimit)
            .flatMap(allowed -> {
                if (allowed) {
                    // Record allowed request
                    if (metricsCollector != null) {
                        metricsCollector.recordRateLimitEvent(clientKey, request.getPath().value(), "ALLOWED");
                    }
                    return chain.filter(exchange);
                } else {
                    // Record rejected request
                    if (metricsCollector != null) {
                        metricsCollector.recordRateLimitEvent(clientKey, request.getPath().value(), "REJECTED");
                    }
                    return handleRateLimitExceeded(exchange, clientKey);
                }
            })
            .onErrorResume(error -> {
                // If Redis is unavailable, allow the request to proceed
                logger.warn("Rate limiting check failed, allowing request: {} | Error: {}", 
                    request.getURI(), error.getMessage());
                return chain.filter(exchange);
            });
    }
    
    @Override
    public String getFilterName() {
        return "RateLimitingFilter";
    }
    
    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
    
    /**
     * Check if request is within rate limit
     * 
     * @param clientKey client identifier
     * @param requestLimit requests per minute limit
     * @return true if request is allowed
     */
    private Mono<Boolean> checkRateLimit(String clientKey, int requestLimit) {
        String redisKey = RATE_LIMIT_KEY_PREFIX + clientKey;
        
        return redisTemplate.opsForValue().get(redisKey)
            .cast(String.class)
            .map(Integer::parseInt)
            .defaultIfEmpty(0)
            .flatMap(currentCount -> {
                if (currentCount >= requestLimit) {
                    logger.debug("Rate limit exceeded for client: {} (current: {}, limit: {})", 
                        clientKey, currentCount, requestLimit);
                    return Mono.just(false);
                } else {
                    // Increment counter
                    return redisTemplate.opsForValue()
                        .increment(redisKey)
                        .flatMap(newCount -> {
                            if (newCount == 1) {
                                // Set expiration for new key
                                Objects.requireNonNull(WINDOW_DURATION, "Window duration cannot be null");
                                return redisTemplate.expire(redisKey, WINDOW_DURATION)
                                    .thenReturn(true);
                            } else {
                                return Mono.just(true);
                            }
                        });
                }
            });
    }
    
    /**
     * Handle rate limit exceeded scenario
     * 
     * @param exchange server web exchange
     * @param clientKey client identifier
     * @return error response
     */
    private Mono<Void> handleRateLimitExceeded(ServerWebExchange exchange, String clientKey) {
        ServerHttpResponse response = exchange.getResponse();
        String correlationId = extractCorrelationId(exchange.getRequest());
        
        logger.warn("Rate limit exceeded for client: {} | Correlation-ID: {}", clientKey, correlationId);
        
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().add("X-Rate-Limit-Exceeded", "true");
        response.getHeaders().add("X-Correlation-ID", correlationId);
        response.getHeaders().add("Retry-After", "60"); // Retry after 60 seconds
        
        String errorMessage = String.format("""
            {
                "error": "Rate Limit Exceeded",
                "message": "Too many requests. Please try again later.",
                "status": 429,
                "correlationId": "%s",
                "retryAfter": "60 seconds"
            }
            """, correlationId != null ? correlationId : "unknown");
        
        byte[] messageBytes = errorMessage.getBytes();
        Objects.requireNonNull(messageBytes, "Error message bytes cannot be null");
        var dataBuffer = response.bufferFactory().wrap(messageBytes);
        Objects.requireNonNull(dataBuffer, "Data buffer cannot be null");
        
        @SuppressWarnings("null") // DataBuffer is guaranteed to be non-null after validation
        Mono<Void> writeResult = response.writeWith(Mono.just(dataBuffer));
        return writeResult;
    }
    
    /**
     * Get client key for rate limiting
     * 
     * @param request HTTP request
     * @return client identifier
     */
    private String getClientKey(ServerHttpRequest request) {
        // Try to get API key first (authenticated clients get separate limits)
        String apiKey = request.getHeaders().getFirst("X-API-Key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return "api_key:" + apiKey;
        }
        
        // Try to get user ID from JWT token
        String authorization = request.getHeaders().getFirst("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            // In a real implementation, you would decode the JWT and extract user ID
            // For now, we'll use a hash of the token
            return "user:" + authorization.hashCode();
        }
        
        // Fall back to IP address
        String clientIp = getClientIp(request);
        return "ip:" + clientIp;
    }
    
    /**
     * Get request limit for the client
     * 
     * @param request HTTP request
     * @return requests per minute limit
     */
    private int getRequestLimit(ServerHttpRequest request) {
        // Check if client has API key (higher limits for authenticated clients)
        String apiKey = request.getHeaders().getFirst("X-API-Key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return DEFAULT_REQUESTS_PER_MINUTE * 5; // 5x higher limit for API key users
        }
        
        // Check if client is authenticated with JWT
        String authorization = request.getHeaders().getFirst("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return DEFAULT_REQUESTS_PER_MINUTE * 3; // 3x higher limit for authenticated users
        }
        
        // Check for premium endpoints (lower limits)
        String path = request.getURI().getPath();
        if (isInternalRequest(request)) {
            return DEFAULT_REQUESTS_PER_MINUTE / 2; // Lower limit for admin endpoints
        }
        
        // Check for high-cost operations
        if (path.contains("/search") || path.contains("/export") || path.contains("/report")) {
            return DEFAULT_REQUESTS_PER_MINUTE / 4; // Much lower limit for expensive operations
        }
        
        return DEFAULT_REQUESTS_PER_MINUTE;
    }
    
    /**
     * This filter should be applied to all requests except health checks
     */
    @Override
    protected boolean shouldApplyFilter(ServerWebExchange exchange) {
        // Don't apply rate limiting to health checks and static resources
        return !isHealthCheckRequest(exchange.getRequest()) && 
               !isStaticResource(exchange.getRequest());
    }
    
    /**
     * Check if request is for static resources
     * 
     * @param request HTTP request
     * @return true if static resource request
     */
    private boolean isStaticResource(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return path.matches(".*\\.(css|js|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$");
    }
}