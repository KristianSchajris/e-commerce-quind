package com.ecommerce.order.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.time.Instant;
import java.util.UUID;

/**
 * Structured logger utility for consistent logging across the order service
 */
public class StructuredLogger {
    
    private final Logger logger;
    private final String serviceName;
    
    public StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.serviceName = "order-service";
    }
    
    public StructuredLogger(String name) {
        this.logger = LoggerFactory.getLogger(name);
        this.serviceName = "order-service";
    }
    
    /**
     * Log business events (order creation, updates, etc.)
     */
    public void logBusinessEvent(String operation, String status, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.BUSINESS_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearMDC();
        }
    }
    
    /**
     * Log technical events (database operations, external calls, etc.)
     */
    public void logTechnicalEvent(String operation, String status, long durationMs, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.TECHNICAL_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearMDC();
        }
    }
    
    /**
     * Log performance events with timing information
     */
    public void logPerformanceEvent(String operation, long durationMs, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.PERFORMANCE_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            MDC.put("timestamp", Instant.now().toString());
            
            if (durationMs > 1000) {
                logger.warn(marker, "Slow operation detected: " + message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearMDC();
        }
    }
    
    /**
     * Log integration events (Kafka, external APIs, etc.)
     */
    public void logIntegrationEvent(String operation, String status, String externalSystem, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.INTEGRATION_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put("externalSystem", externalSystem);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearMDC();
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
                logger.error("Operation failed: " + errorMessage, throwable);
            } else {
                logger.error("Operation failed: " + errorMessage, args);
            }
        } finally {
            clearMDC();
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
     * Set business context for domain operations
     */
    public void setBusinessContext(String orderId, String paymentId) {
        if (orderId != null) {
            MDC.put(LoggingConstants.ORDER_ID, orderId);
        }
        if (paymentId != null) {
            MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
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
        clearMDC();
    }
    
    /**
     * Get the underlying SLF4J logger for direct access when needed
     */
    public Logger getLogger() {
        return logger;
    }
    
    private void clearMDC() {
        // Keep correlation context but clear operation-specific data
        String correlationId = MDC.get(LoggingConstants.CORRELATION_ID);
        String traceId = MDC.get(LoggingConstants.TRACE_ID);
        String userId = MDC.get(LoggingConstants.USER_ID);
        String orderId = MDC.get(LoggingConstants.ORDER_ID);
        String paymentId = MDC.get(LoggingConstants.PAYMENT_ID);
        
        MDC.clear();
        
        // Restore context
        if (correlationId != null) MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
        if (traceId != null) MDC.put(LoggingConstants.TRACE_ID, traceId);
        if (userId != null) MDC.put(LoggingConstants.USER_ID, userId);
        if (orderId != null) MDC.put(LoggingConstants.ORDER_ID, orderId);
        if (paymentId != null) MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
    }
}