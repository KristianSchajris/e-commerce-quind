package com.ecommerce.payment.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Structured logger utility for consistent logging across the payment service
 */
public class StructuredLogger {
    
    private final Logger logger;
    private final String serviceName;
    
    public StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.serviceName = "payment-service";
    }
    
    public StructuredLogger(String name) {
        this.logger = LoggerFactory.getLogger(name);
        this.serviceName = "payment-service";
    }
    
    /**
     * Log payment business events
     */
    public void logPaymentEvent(String operation, String status, String paymentId, BigDecimal amount, String paymentMethod, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.BUSINESS_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
            if (amount != null) {
                MDC.put(LoggingConstants.PAYMENT_AMOUNT, amount.toString());
            }
            if (paymentMethod != null) {
                MDC.put(LoggingConstants.PAYMENT_METHOD, paymentMethod);
            }
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log fraud detection events
     */
    public void logFraudEvent(String paymentId, String riskLevel, String reason, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.FRAUD_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
            MDC.put("riskLevel", riskLevel);
            MDC.put("fraudReason", reason);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.warn(marker, message, args);
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log external payment provider interactions
     */
    public void logExternalPaymentCall(String operation, String provider, String externalPaymentId, long durationMs, String status, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.INTEGRATION_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            MDC.put("paymentProvider", provider);
            if (externalPaymentId != null) {
                MDC.put(LoggingConstants.EXTERNAL_PAYMENT_ID, externalPaymentId);
            }
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log technical events (database operations, etc.)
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
            clearOperationMDC();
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
            
            if (durationMs > 2000) { // Payment operations should be faster
                logger.warn(marker, "Slow payment operation detected: " + message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log security events
     */
    public void logSecurityEvent(String operation, String securityLevel, String reason, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.SECURITY_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put("securityLevel", securityLevel);
            MDC.put("securityReason", reason);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.warn(marker, message, args);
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
                logger.error("Payment operation failed: " + errorMessage, throwable);
            } else {
                logger.error("Payment operation failed: " + errorMessage, args);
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
     * Set business context for payment operations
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
        MDC.clear();
    }
    
    /**
     * Get the underlying SLF4J logger for direct access when needed
     */
    public Logger getLogger() {
        return logger;
    }
    
    private void clearOperationMDC() {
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