package com.ecommerce.gateway.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.time.Instant;
import java.util.UUID;

/**
 * Structured logger utility for consistent logging across the API gateway
 */
public class StructuredLogger {
    
    private final Logger logger;
    private final String serviceName;
    
    public StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.serviceName = "api-gateway";
    }
    
    public StructuredLogger(String name) {
        this.logger = LoggerFactory.getLogger(name);
        this.serviceName = "api-gateway";
    }
    
    /**
     * Log HTTP access events
     */
    public void logAccessEvent(String httpMethod, String requestPath, int httpStatus, long durationMs, String clientIp, String userAgent, String targetService, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.ACCESS_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, LoggingConstants.ROUTE_REQUEST);
            MDC.put(LoggingConstants.HTTP_METHOD, httpMethod);
            MDC.put(LoggingConstants.REQUEST_PATH, requestPath);
            MDC.put(LoggingConstants.HTTP_STATUS, String.valueOf(httpStatus));
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            MDC.put(LoggingConstants.CLIENT_IP, clientIp);
            MDC.put(LoggingConstants.USER_AGENT, userAgent);
            if (targetService != null) {
                MDC.put(LoggingConstants.TARGET_SERVICE, targetService);
            }
            MDC.put("timestamp", Instant.now().toString());
            
            if (httpStatus >= 400) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log rate limiting events
     */
    public void logRateLimitEvent(String rateLimitKey, String status, int currentRequests, int maxRequests, String clientIp, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.RATE_LIMIT_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, LoggingConstants.RATE_LIMIT_CHECK);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.RATE_LIMIT_KEY, rateLimitKey);
            MDC.put(LoggingConstants.CLIENT_IP, clientIp);
            MDC.put("currentRequests", String.valueOf(currentRequests));
            MDC.put("maxRequests", String.valueOf(maxRequests));
            MDC.put("timestamp", Instant.now().toString());
            
            if (LoggingConstants.RATE_LIMITED.equals(status)) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log circuit breaker events
     */
    public void logCircuitBreakerEvent(String targetService, String circuitState, int failureCount, int threshold, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.TECHNICAL_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, LoggingConstants.CIRCUIT_BREAKER_CHECK);
            MDC.put(LoggingConstants.TARGET_SERVICE, targetService);
            MDC.put("circuitState", circuitState);
            MDC.put("failureCount", String.valueOf(failureCount));
            MDC.put("threshold", String.valueOf(threshold));
            MDC.put("timestamp", Instant.now().toString());
            
            if ("OPEN".equals(circuitState)) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log security events (authentication, authorization, etc.)
     */
    public void logSecurityEvent(String operation, String status, String clientIp, String userAgent, String securityReason, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.SECURITY_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.CLIENT_IP, clientIp);
            MDC.put(LoggingConstants.USER_AGENT, userAgent);
            MDC.put("securityReason", securityReason);
            MDC.put("timestamp", Instant.now().toString());
            
            if (LoggingConstants.BLOCKED.equals(status) || LoggingConstants.FAILURE.equals(status)) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log service health check events
     */
    public void logHealthCheckEvent(String targetService, String status, long responseTimeMs, String healthEndpoint, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.TECHNICAL_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, LoggingConstants.HEALTH_CHECK);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.TARGET_SERVICE, targetService);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(responseTimeMs));
            MDC.put("healthEndpoint", healthEndpoint);
            MDC.put("timestamp", Instant.now().toString());
            
            if (LoggingConstants.FAILURE.equals(status)) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log performance events with timing information
     */
    public void logPerformanceEvent(String operation, long durationMs, String targetService, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.PERFORMANCE_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            if (targetService != null) {
                MDC.put(LoggingConstants.TARGET_SERVICE, targetService);
            }
            MDC.put("timestamp", Instant.now().toString());
            
            if (durationMs > 3000) { // Gateway operations should be fast
                logger.warn(marker, "Slow gateway operation detected: " + message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log errors with structured information
     */
    public void logError(String operation, String errorCode, String errorMessage, Throwable throwable, Object... args) {
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, LoggingConstants.FAILURE);
            MDC.put(LoggingConstants.ERROR_CODE, errorCode);
            MDC.put(LoggingConstants.ERROR_MESSAGE, errorMessage);
            MDC.put("timestamp", Instant.now().toString());
            
            if (throwable != null) {
                logger.error("Gateway operation failed: " + errorMessage, throwable);
            } else {
                logger.error("Gateway operation failed: " + errorMessage, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Set correlation context for request tracing
     */
    public void setCorrelationContext(String correlationId, String traceId, String userId) {
        if (correlationId != null) {
            MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
        }
        if (traceId != null) {
            MDC.put(LoggingConstants.TRACE_ID, traceId);
        }
        if (userId != null) {
            MDC.put(LoggingConstants.USER_ID, userId);
        }
    }
    
    /**
     * Set request context for HTTP operations
     */
    public void setRequestContext(String requestId, String httpMethod, String requestPath, String clientIp) {
        if (requestId != null) {
            MDC.put(LoggingConstants.REQUEST_ID, requestId);
        }
        if (httpMethod != null) {
            MDC.put(LoggingConstants.HTTP_METHOD, httpMethod);
        }
        if (requestPath != null) {
            MDC.put(LoggingConstants.REQUEST_PATH, requestPath);
        }
        if (clientIp != null) {
            MDC.put(LoggingConstants.CLIENT_IP, clientIp);
        }
    }
    
    /**
     * Generate correlation ID if not present
     */
    public String ensureCorrelationId() {
        String correlationId = MDC.get(LoggingConstants.CORRELATION_ID);
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
            MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
        }
        return correlationId;
    }
    
    /**
     * Clear all MDC context
     */
    public void clearContext() {
        MDC.clear();
    }
    
    /**
     * Get the underlying SLF4J logger for direct access when needed
     */
    public Logger getLogger() {
        return logger;
    }
    
    private void clearOperationMDC() {
        // Keep correlation and request context but clear operation-specific data
        String correlationId = MDC.get(LoggingConstants.CORRELATION_ID);
        String traceId = MDC.get(LoggingConstants.TRACE_ID);
        String userId = MDC.get(LoggingConstants.USER_ID);
        String requestId = MDC.get(LoggingConstants.REQUEST_ID);
        String httpMethod = MDC.get(LoggingConstants.HTTP_METHOD);
        String requestPath = MDC.get(LoggingConstants.REQUEST_PATH);
        String clientIp = MDC.get(LoggingConstants.CLIENT_IP);
        
        MDC.clear();
        
        // Restore context
        if (correlationId != null) MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
        if (traceId != null) MDC.put(LoggingConstants.TRACE_ID, traceId);
        if (userId != null) MDC.put(LoggingConstants.USER_ID, userId);
        if (requestId != null) MDC.put(LoggingConstants.REQUEST_ID, requestId);
        if (httpMethod != null) MDC.put(LoggingConstants.HTTP_METHOD, httpMethod);
        if (requestPath != null) MDC.put(LoggingConstants.REQUEST_PATH, requestPath);
        if (clientIp != null) MDC.put(LoggingConstants.CLIENT_IP, clientIp);
    }
}