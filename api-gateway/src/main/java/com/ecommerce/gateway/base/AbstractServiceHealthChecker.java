package com.ecommerce.gateway.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Abstract Service Health Checker
 * 
 * Base implementation for service health checkers providing common functionality.
 * Implements Template Method pattern for consistent health checking behavior.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Defines health check execution template
 * - Strategy Pattern: Concrete checkers implement service-specific logic
 * - Circuit Breaker Pattern: Handles health check failures gracefully
 * 
 * Benefits:
 * - Reduces code duplication
 * - Ensures consistent health checking
 * - Centralizes error handling
 * - Provides standardized health responses
 */
public abstract class AbstractServiceHealthChecker implements ServiceHealthChecker {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final WebClient webClient;
    
    // Health check thresholds
    protected static final long SLOW_RESPONSE_THRESHOLD_MS = 5000;
    protected static final long WARNING_RESPONSE_THRESHOLD_MS = 2000;
    
    /**
     * Constructor with WebClient dependency
     * 
     * @param webClient WebClient for making health check requests
     */
    protected AbstractServiceHealthChecker(WebClient webClient) {
        this.webClient = webClient;
    }
    
    /**
     * Template method for health checking
     * Provides common pre/post processing with service-specific logic
     */
    @Override
    public final Mono<Map<String, Object>> checkHealth() {
        long startTime = System.currentTimeMillis();
        Instant timestamp = Instant.now();
        
        logger.debug("Starting health check for service: {}", getServiceName());
        
        return performHealthCheck()
            .map(response -> processHealthResponse(response, startTime, timestamp))
            .timeout(getTimeout())
            .onErrorResume(error -> handleHealthCheckError(error, startTime, timestamp))
            .doOnSuccess(result -> logHealthCheckResult(result, startTime))
            .doOnError(error -> logger.error("Health check failed for service: {} | Error: {}", 
                getServiceName(), error.getMessage()));
    }
    
    /**
     * Perform the actual health check request
     * Can be overridden for custom health check logic
     * 
     * @return health check response
     */
    @SuppressWarnings("unchecked")
    protected Mono<Map<String, Object>> performHealthCheck() {
        String healthUrl = getHealthUrl();
        Objects.requireNonNull(healthUrl, "Health URL cannot be null");
        return webClient.get()
            .uri(healthUrl)
            .headers(headers -> {
                getHealthCheckHeaders().forEach((key, value) -> {
                    if (key != null && value != null) {
                        Objects.requireNonNull(key, "Header key cannot be null");
                        Objects.requireNonNull(value, "Header value cannot be null");
                        headers.add(key, value);
                    }
                });
            })
            .retrieve()
            .bodyToMono(Map.class)
            .map(rawMap -> (Map<String, Object>) rawMap);
    }
    
    /**
     * Process successful health check response
     * 
     * @param response health check response
     * @param startTime request start time
     * @param timestamp request timestamp
     * @return processed health response
     */
    protected Map<String, Object> processHealthResponse(
        Map<String, Object> response, 
        long startTime, 
        Instant timestamp
    ) {
        long responseTime = System.currentTimeMillis() - startTime;
        
        Map<String, Object> result = new HashMap<>();
        result.put("service", getServiceName());
        result.put("url", getHealthUrl());
        result.put("responseTime", responseTime + "ms");
        result.put("timestamp", timestamp.toString());
        result.put("healthy", isHealthy(response));
        
        // Include original response status
        Object status = response.get("status");
        result.put("status", status != null ? status : "UNKNOWN");
        
        // Include additional details if present
        Object components = response.get("components");
        if (components != null) {
            result.put("components", components);
        }
        
        Object details = response.get("details");
        if (details != null) {
            result.put("details", details);
        }
        
        // Add performance indicators
        if (responseTime > SLOW_RESPONSE_THRESHOLD_MS) {
            result.put("performance", "SLOW");
            result.put("performanceWarning", "Response time exceeds " + SLOW_RESPONSE_THRESHOLD_MS + "ms");
        } else if (responseTime > WARNING_RESPONSE_THRESHOLD_MS) {
            result.put("performance", "WARNING");
            result.put("performanceWarning", "Response time exceeds " + WARNING_RESPONSE_THRESHOLD_MS + "ms");
        } else {
            result.put("performance", "GOOD");
        }
        
        return result;
    }
    
    /**
     * Handle health check errors
     * 
     * @param error the error that occurred
     * @param startTime request start time
     * @param timestamp request timestamp
     * @return error health response
     */
    protected Mono<Map<String, Object>> handleHealthCheckError(
        Throwable error, 
        long startTime, 
        Instant timestamp
    ) {
        long responseTime = System.currentTimeMillis() - startTime;
        
        logger.warn("Health check failed for service: {} | Response time: {}ms | Error: {}", 
            getServiceName(), responseTime, error.getMessage());
        
        Map<String, Object> errorResult = new HashMap<>();
        errorResult.put("service", getServiceName());
        errorResult.put("url", getHealthUrl());
        errorResult.put("responseTime", responseTime + "ms");
        errorResult.put("timestamp", timestamp.toString());
        errorResult.put("healthy", false);
        errorResult.put("status", "DOWN");
        errorResult.put("error", error.getMessage());
        errorResult.put("errorType", error.getClass().getSimpleName());
        
        // Categorize error types
        if (error instanceof java.util.concurrent.TimeoutException) {
            errorResult.put("errorCategory", "TIMEOUT");
        } else if (error instanceof java.net.ConnectException) {
            errorResult.put("errorCategory", "CONNECTION_REFUSED");
        } else if (error instanceof java.net.UnknownHostException) {
            errorResult.put("errorCategory", "DNS_RESOLUTION");
        } else {
            errorResult.put("errorCategory", "UNKNOWN");
        }
        
        return Mono.just(errorResult);
    }
    
    /**
     * Log health check result
     * 
     * @param result health check result
     * @param startTime request start time
     */
    protected void logHealthCheckResult(Map<String, Object> result, long startTime) {
        long responseTime = System.currentTimeMillis() - startTime;
        boolean healthy = (Boolean) result.getOrDefault("healthy", false);
        String status = (String) result.getOrDefault("status", "UNKNOWN");
        
        if (healthy) {
            if (responseTime > SLOW_RESPONSE_THRESHOLD_MS) {
                logger.warn("Health check SLOW for service: {} | Status: {} | Response time: {}ms", 
                    getServiceName(), status, responseTime);
            } else {
                logger.debug("Health check OK for service: {} | Status: {} | Response time: {}ms", 
                    getServiceName(), status, responseTime);
            }
        } else {
            logger.error("Health check FAILED for service: {} | Status: {} | Response time: {}ms", 
                getServiceName(), status, responseTime);
        }
    }
    
    /**
     * Get default timeout for health checks
     * Can be overridden by concrete implementations
     */
    @Override
    public Duration getTimeout() {
        return Duration.ofSeconds(10);
    }
    
    /**
     * Get default health check headers
     * Can be overridden by concrete implementations
     */
    @Override
    public Map<String, String> getHealthCheckHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", "API-Gateway-Health-Checker/" + getServiceName());
        headers.put("Accept", "application/json");
        headers.put("Cache-Control", "no-cache");
        return headers;
    }
    
    /**
     * Default implementation of isHealthy
     * Can be overridden for service-specific health logic
     */
    @Override
    public boolean isHealthy(Map<String, Object> healthResponse) {
        if (healthResponse == null) {
            return false;
        }
        
        Object status = healthResponse.get("status");
        if (status == null) {
            return false;
        }
        
        String statusStr = status.toString().toUpperCase();
        return "UP".equals(statusStr) || 
               "HEALTHY".equals(statusStr) || 
               "OK".equals(statusStr);
    }
    
    /**
     * Abstract methods to be implemented by concrete health checkers
     */
    
    /**
     * Get the name of the service being checked
     * 
     * @return service name
     */
    @Override
    public abstract String getServiceName();
    
    /**
     * Get the health check URL for the service
     * 
     * @return health check URL
     */
    @Override
    public abstract String getHealthUrl();
}