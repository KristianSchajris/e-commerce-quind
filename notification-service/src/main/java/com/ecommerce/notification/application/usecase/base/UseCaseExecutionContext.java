package com.ecommerce.notification.application.usecase.base;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Use Case Execution Context
 * 
 * Context object that carries execution information throughout use case processing.
 * Contains correlation ID, user information, timing data, and additional context.
 * 
 * Application Layer:
 * - Execution context management
 * - Cross-cutting concern data
 * - Tracing and auditing support
 */
public class UseCaseExecutionContext {
    
    private final String correlationId;
    private final String userId;
    private final Instant startTime;
    private final Map<String, Object> contextData;
    
    /**
     * Constructor for use case execution context
     * 
     * @param correlationId correlation ID for tracing
     * @param userId user ID for auditing (can be null)
     * @param startTime execution start time
     */
    public UseCaseExecutionContext(String correlationId, String userId, Instant startTime) {
        this.correlationId = Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        this.userId = userId;
        this.startTime = Objects.requireNonNull(startTime, "Start time cannot be null");
        this.contextData = new HashMap<>();
    }
    
    /**
     * Get correlation ID
     * 
     * @return correlation ID
     */
    public String getCorrelationId() {
        return correlationId;
    }
    
    /**
     * Get user ID
     * 
     * @return user ID or null if not available
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Get execution start time
     * 
     * @return start time
     */
    public Instant getStartTime() {
        return startTime;
    }
    
    /**
     * Get execution duration up to now
     * 
     * @return duration in milliseconds
     */
    public long getExecutionDurationMs() {
        return Instant.now().toEpochMilli() - startTime.toEpochMilli();
    }
    
    /**
     * Add context data
     * 
     * @param key data key
     * @param value data value
     */
    public void addContextData(String key, Object value) {
        contextData.put(key, value);
    }
    
    /**
     * Get context data
     * 
     * @param key data key
     * @return data value or null if not found
     */
    public Object getContextData(String key) {
        return contextData.get(key);
    }
    
    /**
     * Get context data with type casting
     * 
     * @param key data key
     * @param type expected type
     * @param <T> type parameter
     * @return typed data value or null if not found or wrong type
     */
    @SuppressWarnings("unchecked")
    public <T> T getContextData(String key, Class<T> type) {
        Object value = contextData.get(key);
        if (value != null && type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }
    
    /**
     * Check if context data exists
     * 
     * @param key data key
     * @return true if data exists
     */
    public boolean hasContextData(String key) {
        return contextData.containsKey(key);
    }
    
    /**
     * Get all context data
     * 
     * @return immutable copy of context data
     */
    public Map<String, Object> getAllContextData() {
        return Map.copyOf(contextData);
    }
    
    /**
     * Create a copy of this context with additional data
     * 
     * @param key additional data key
     * @param value additional data value
     * @return new context with additional data
     */
    public UseCaseExecutionContext withContextData(String key, Object value) {
        UseCaseExecutionContext newContext = new UseCaseExecutionContext(correlationId, userId, startTime);
        newContext.contextData.putAll(this.contextData);
        newContext.contextData.put(key, value);
        return newContext;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UseCaseExecutionContext that = (UseCaseExecutionContext) o;
        return Objects.equals(correlationId, that.correlationId) &&
               Objects.equals(userId, that.userId) &&
               Objects.equals(startTime, that.startTime) &&
               Objects.equals(contextData, that.contextData);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(correlationId, userId, startTime, contextData);
    }
    
    @Override
    public String toString() {
        return "UseCaseExecutionContext{" +
               "correlationId='" + correlationId + '\'' +
               ", userId='" + userId + '\'' +
               ", startTime=" + startTime +
               ", executionDurationMs=" + getExecutionDurationMs() +
               ", contextDataKeys=" + contextData.keySet() +
               '}';
    }
}