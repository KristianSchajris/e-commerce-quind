package com.ecommerce.order.infrastructure.logging;

import com.ecommerce.order.domain.event.DomainEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Business Event Logger
 * 
 * Specialized logger for business events and domain events.
 * Provides structured logging for business intelligence and audit trails.
 * 
 * Design Patterns Applied:
 * - Observer Pattern: Observes and logs business events
 * - Strategy Pattern: Different logging strategies for different event types
 * 
 * Observability:
 * - Business event tracking and analytics
 * - Audit trail for compliance
 * - Performance monitoring for business operations
 */
@Component
public class BusinessEventLogger {
    
    private static final Logger businessLogger = LoggerFactory.getLogger("com.ecommerce.order.business");
    private static final Logger performanceLogger = LoggerFactory.getLogger("com.ecommerce.order.performance");
    
    private final ObjectMapper objectMapper;
    
    public BusinessEventLogger(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper cannot be null");
    }
    
    /**
     * Log domain event for business intelligence
     * 
     * @param event domain event to log
     */
    public void logDomainEvent(DomainEvent event) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventId", event.getEventId());
            eventData.put("eventType", event.getEventType());
            eventData.put("aggregateId", event.getAggregateId());
            eventData.put("aggregateType", "Order"); // hardcoded since getAggregateType() doesn't exist
            eventData.put("correlationId", event.getCorrelationId());
            eventData.put("causationId", null); // getCausationId() doesn't exist in DomainEvent
            eventData.put("occurredOn", event.getOccurredOn());
            eventData.put("version", event.getVersion());
            eventData.put("payload", objectMapper.writeValueAsString(event));
            
            // Set MDC for structured logging - correlation ID is automatically propagated
            MDC.put("eventType", event.getEventType());
            MDC.put("aggregateId", event.getAggregateId());
            // Note: correlationId is already in MDC from CorrelationIdFilter
            if (event.getCorrelationId() != null) {
                MDC.put("correlationId", event.getCorrelationId());
            }
            
            businessLogger.info("Domain event occurred: {}", objectMapper.writeValueAsString(eventData));
            
        } catch (JsonProcessingException e) {
            businessLogger.error("Failed to serialize domain event: {}", event.getEventType(), e);
        } finally {
            // Clean up MDC (keep correlationId as it's managed by CorrelationIdFilter)
            MDC.remove("eventType");
            MDC.remove("aggregateId");
        }
    }
    
    /**
     * Log business operation for analytics
     * 
     * @param operation operation name
     * @param entityId entity identifier
     * @param entityType entity type
     * @param details additional operation details
     */
    public void logBusinessOperation(String operation, String entityId, String entityType, Map<String, Object> details) {
        try {
            Map<String, Object> operationData = new HashMap<>();
            operationData.put("operation", operation);
            operationData.put("entityId", entityId);
            operationData.put("entityType", entityType);
            operationData.put("timestamp", Instant.now());
            operationData.put("correlationId", MDC.get("correlationId"));
            
            if (details != null) {
                operationData.put("details", details);
            }
            
            // Set MDC for structured logging
            MDC.put("operation", operation);
            MDC.put("entityType", entityType);
            MDC.put("entityId", entityId);
            
            businessLogger.info("Business operation: {}", objectMapper.writeValueAsString(operationData));
            
        } catch (JsonProcessingException e) {
            businessLogger.error("Failed to serialize business operation: {}", operation, e);
        } finally {
            // Clean up MDC
            MDC.remove("operation");
            MDC.remove("entityType");
            MDC.remove("entityId");
        }
    }
    
    /**
     * Log performance metrics
     * 
     * @param operation operation name
     * @param durationMs operation duration in milliseconds
     * @param success whether operation was successful
     * @param additionalMetrics additional performance metrics
     */
    public void logPerformanceMetrics(String operation, long durationMs, boolean success, Map<String, Object> additionalMetrics) {
        try {
            Map<String, Object> metricsData = new HashMap<>();
            metricsData.put("operation", operation);
            metricsData.put("durationMs", durationMs);
            metricsData.put("success", success);
            metricsData.put("timestamp", Instant.now());
            metricsData.put("correlationId", MDC.get("correlationId"));
            
            if (additionalMetrics != null) {
                metricsData.putAll(additionalMetrics);
            }
            
            // Set MDC for structured logging
            MDC.put("operation", operation);
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("success", String.valueOf(success));
            
            if (durationMs > 5000) { // Log as warning if operation takes more than 5 seconds
                performanceLogger.warn("Slow operation detected: {}", objectMapper.writeValueAsString(metricsData));
            } else {
                performanceLogger.info("Performance metrics: {}", objectMapper.writeValueAsString(metricsData));
            }
            
        } catch (JsonProcessingException e) {
            performanceLogger.error("Failed to serialize performance metrics: {}", operation, e);
        } finally {
            // Clean up MDC
            MDC.remove("operation");
            MDC.remove("durationMs");
            MDC.remove("success");
        }
    }
    
    /**
     * Log error with business context
     * 
     * @param operation operation that failed
     * @param entityId entity identifier
     * @param entityType entity type
     * @param error error that occurred
     * @param additionalContext additional error context
     */
    public void logBusinessError(String operation, String entityId, String entityType, Throwable error, Map<String, Object> additionalContext) {
        try {
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("operation", operation);
            errorData.put("entityId", entityId);
            errorData.put("entityType", entityType);
            errorData.put("errorType", error.getClass().getSimpleName());
            errorData.put("errorMessage", error.getMessage());
            errorData.put("timestamp", Instant.now());
            errorData.put("correlationId", MDC.get("correlationId"));
            
            if (additionalContext != null) {
                errorData.put("context", additionalContext);
            }
            
            // Set MDC for structured logging
            MDC.put("operation", operation);
            MDC.put("entityType", entityType);
            MDC.put("entityId", entityId);
            MDC.put("errorType", error.getClass().getSimpleName());
            
            businessLogger.error("Business operation failed: {}", objectMapper.writeValueAsString(errorData), error);
            
        } catch (JsonProcessingException e) {
            businessLogger.error("Failed to serialize business error for operation: {}", operation, e);
        } finally {
            // Clean up MDC
            MDC.remove("operation");
            MDC.remove("entityType");
            MDC.remove("entityId");
            MDC.remove("errorType");
        }
    }
    
    /**
     * Log user action for audit trail
     * 
     * @param userId user identifier
     * @param action action performed
     * @param resourceId resource identifier
     * @param resourceType resource type
     * @param result action result
     */
    public void logUserAction(String userId, String action, String resourceId, String resourceType, String result) {
        try {
            Map<String, Object> auditData = new HashMap<>();
            auditData.put("userId", userId);
            auditData.put("action", action);
            auditData.put("resourceId", resourceId);
            auditData.put("resourceType", resourceType);
            auditData.put("result", result);
            auditData.put("timestamp", Instant.now());
            auditData.put("correlationId", MDC.get("correlationId"));
            
            // Set MDC for structured logging
            MDC.put("userId", userId);
            MDC.put("action", action);
            MDC.put("resourceType", resourceType);
            MDC.put("result", result);
            
            businessLogger.info("User action: {}", objectMapper.writeValueAsString(auditData));
            
        } catch (JsonProcessingException e) {
            businessLogger.error("Failed to serialize user action: {} by user: {}", action, userId, e);
        } finally {
            // Clean up MDC
            MDC.remove("userId");
            MDC.remove("action");
            MDC.remove("resourceType");
            MDC.remove("result");
        }
    }
}