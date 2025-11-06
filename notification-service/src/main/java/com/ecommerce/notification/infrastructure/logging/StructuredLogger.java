package com.ecommerce.notification.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.time.Instant;
import java.util.UUID;

/**
 * Structured logger utility for consistent logging across the notification service
 */
public class StructuredLogger {
    
    private final Logger logger;
    private final String serviceName;
    
    public StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.serviceName = "notification-service";
    }
    
    public StructuredLogger(String name) {
        this.logger = LoggerFactory.getLogger(name);
        this.serviceName = "notification-service";
    }
    
    /**
     * Log notification business events
     */
    public void logNotificationEvent(String operation, String status, String notificationId, String notificationType, String channel, String recipient, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.BUSINESS_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            if (notificationId != null) {
                MDC.put(LoggingConstants.NOTIFICATION_ID, notificationId);
            }
            if (notificationType != null) {
                MDC.put(LoggingConstants.NOTIFICATION_TYPE, notificationType);
            }
            if (channel != null) {
                MDC.put(LoggingConstants.NOTIFICATION_CHANNEL, channel);
            }
            if (recipient != null) {
                // Hash or mask recipient for privacy
                MDC.put(LoggingConstants.RECIPIENT, maskRecipient(recipient));
            }
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log delivery events with detailed information
     */
    public void logDeliveryEvent(String notificationId, String channel, String status, long durationMs, String externalId, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.DELIVERY_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, "DELIVERY");
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.NOTIFICATION_ID, notificationId);
            MDC.put(LoggingConstants.NOTIFICATION_CHANNEL, channel);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            if (externalId != null) {
                MDC.put("externalDeliveryId", externalId);
            }
            MDC.put("timestamp", Instant.now().toString());
            
            if (LoggingConstants.FAILED_DELIVERY.equals(status)) {
                logger.warn(marker, message, args);
            } else {
                logger.info(marker, message, args);
            }
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log external service integration events (email providers, SMS gateways, etc.)
     */
    public void logExternalServiceCall(String operation, String provider, String channel, long durationMs, String status, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.INTEGRATION_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, operation);
            MDC.put(LoggingConstants.STATUS, status);
            MDC.put(LoggingConstants.DURATION_MS, String.valueOf(durationMs));
            MDC.put("externalProvider", provider);
            MDC.put(LoggingConstants.NOTIFICATION_CHANNEL, channel);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.info(marker, message, args);
        } finally {
            clearOperationMDC();
        }
    }
    
    /**
     * Log retry attempts for failed notifications
     */
    public void logRetryEvent(String notificationId, String channel, int attemptNumber, int maxAttempts, String reason, String message, Object... args) {
        Marker marker = MarkerFactory.getMarker(LoggingConstants.DELIVERY_EVENT);
        
        try {
            MDC.put(LoggingConstants.SERVICE_NAME, serviceName);
            MDC.put(LoggingConstants.OPERATION, LoggingConstants.RETRY_NOTIFICATION);
            MDC.put(LoggingConstants.STATUS, LoggingConstants.RETRY);
            MDC.put(LoggingConstants.NOTIFICATION_ID, notificationId);
            MDC.put(LoggingConstants.NOTIFICATION_CHANNEL, channel);
            MDC.put("attemptNumber", String.valueOf(attemptNumber));
            MDC.put("maxAttempts", String.valueOf(maxAttempts));
            MDC.put("retryReason", reason);
            MDC.put("timestamp", Instant.now().toString());
            
            logger.warn(marker, message, args);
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
            
            if (durationMs > 5000) { // Notification operations should be fast
                logger.warn(marker, "Slow notification operation detected: " + message, args);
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
                logger.error("Notification operation failed: " + errorMessage, throwable);
            } else {
                logger.error("Notification operation failed: " + errorMessage, args);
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
     * Set business context for notification operations
     */
    public void setBusinessContext(String orderId, String paymentId, String notificationId) {
        if (orderId != null) {
            MDC.put(LoggingConstants.ORDER_ID, orderId);
        }
        if (paymentId != null) {
            MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
        }
        if (notificationId != null) {
            MDC.put(LoggingConstants.NOTIFICATION_ID, notificationId);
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
    
    /**
     * Mask recipient information for privacy
     */
    private String maskRecipient(String recipient) {
        if (recipient == null || recipient.length() < 4) {
            return "***";
        }
        
        if (recipient.contains("@")) {
            // Email masking
            String[] parts = recipient.split("@");
            String localPart = parts[0];
            String domain = parts[1];
            
            if (localPart.length() <= 2) {
                return "***@" + domain;
            }
            
            return localPart.substring(0, 2) + "***@" + domain;
        } else {
            // Phone number or other identifier masking
            return recipient.substring(0, 2) + "***" + recipient.substring(recipient.length() - 2);
        }
    }
    
    private void clearOperationMDC() {
        // Keep correlation context but clear operation-specific data
        String correlationId = MDC.get(LoggingConstants.CORRELATION_ID);
        String traceId = MDC.get(LoggingConstants.TRACE_ID);
        String userId = MDC.get(LoggingConstants.USER_ID);
        String orderId = MDC.get(LoggingConstants.ORDER_ID);
        String paymentId = MDC.get(LoggingConstants.PAYMENT_ID);
        String notificationId = MDC.get(LoggingConstants.NOTIFICATION_ID);
        
        MDC.clear();
        
        // Restore context
        if (correlationId != null) MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
        if (traceId != null) MDC.put(LoggingConstants.TRACE_ID, traceId);
        if (userId != null) MDC.put(LoggingConstants.USER_ID, userId);
        if (orderId != null) MDC.put(LoggingConstants.ORDER_ID, orderId);
        if (paymentId != null) MDC.put(LoggingConstants.PAYMENT_ID, paymentId);
        if (notificationId != null) MDC.put(LoggingConstants.NOTIFICATION_ID, notificationId);
    }
}