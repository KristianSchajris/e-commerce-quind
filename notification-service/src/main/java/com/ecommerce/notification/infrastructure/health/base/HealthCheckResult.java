package com.ecommerce.notification.infrastructure.health.base;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Health Check Result
 * 
 * Data class that represents the result of a health check operation.
 * Contains health status, timing information, error details, and component-specific data.
 * 
 * Infrastructure Layer:
 * - Health check result representation
 * - Health status data
 * - Component health information
 */
public class HealthCheckResult {
    
    private final boolean healthy;
    private final String componentName;
    private final Instant checkTime;
    private final String errorMessage;
    private final Map<String, Object> details;
    
    /**
     * Constructor for successful health check
     * 
     * @param componentName name of the component
     * @param checkTime time when check was performed
     * @param details additional health details
     */
    public HealthCheckResult(String componentName, Instant checkTime, Map<String, Object> details) {
        this.healthy = true;
        this.componentName = Objects.requireNonNull(componentName, "Component name cannot be null");
        this.checkTime = Objects.requireNonNull(checkTime, "Check time cannot be null");
        this.errorMessage = null;
        this.details = details != null ? new HashMap<>(details) : new HashMap<>();
    }
    
    /**
     * Constructor for failed health check
     * 
     * @param componentName name of the component
     * @param checkTime time when check was performed
     * @param errorMessage error message describing the failure
     * @param details additional health details
     */
    public HealthCheckResult(String componentName, Instant checkTime, String errorMessage, Map<String, Object> details) {
        this.healthy = false;
        this.componentName = Objects.requireNonNull(componentName, "Component name cannot be null");
        this.checkTime = Objects.requireNonNull(checkTime, "Check time cannot be null");
        this.errorMessage = errorMessage;
        this.details = details != null ? new HashMap<>(details) : new HashMap<>();
    }
    
    /**
     * Create successful health check result
     * 
     * @param componentName component name
     * @return successful health check result
     */
    public static HealthCheckResult healthy(String componentName) {
        return new HealthCheckResult(componentName, Instant.now(), Map.of());
    }
    
    /**
     * Create successful health check result with details
     * 
     * @param componentName component name
     * @param details health details
     * @return successful health check result
     */
    public static HealthCheckResult healthy(String componentName, Map<String, Object> details) {
        return new HealthCheckResult(componentName, Instant.now(), details);
    }
    
    /**
     * Create failed health check result
     * 
     * @param componentName component name
     * @param errorMessage error message
     * @return failed health check result
     */
    public static HealthCheckResult unhealthy(String componentName, String errorMessage) {
        return new HealthCheckResult(componentName, Instant.now(), errorMessage, Map.of());
    }
    
    /**
     * Create failed health check result with details
     * 
     * @param componentName component name
     * @param errorMessage error message
     * @param details health details
     * @return failed health check result
     */
    public static HealthCheckResult unhealthy(String componentName, String errorMessage, Map<String, Object> details) {
        return new HealthCheckResult(componentName, Instant.now(), errorMessage, details);
    }
    
    /**
     * Create failed health check result from exception
     * 
     * @param componentName component name
     * @param exception exception that caused the failure
     * @return failed health check result
     */
    public static HealthCheckResult unhealthy(String componentName, Exception exception) {
        Map<String, Object> details = Map.of(
            "exceptionType", exception.getClass().getSimpleName(),
            "exceptionMessage", exception.getMessage() != null ? exception.getMessage() : "No message"
        );
        return new HealthCheckResult(componentName, Instant.now(), exception.getMessage(), details);
    }
    
    /**
     * Check if the component is healthy
     * 
     * @return true if healthy, false otherwise
     */
    public boolean isHealthy() {
        return healthy;
    }
    
    /**
     * Get component name
     * 
     * @return component name
     */
    public String getComponentName() {
        return componentName;
    }
    
    /**
     * Get check time
     * 
     * @return time when check was performed
     */
    public Instant getCheckTime() {
        return checkTime;
    }
    
    /**
     * Get error message
     * 
     * @return error message or null if healthy
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Get health details
     * 
     * @return immutable copy of health details
     */
    public Map<String, Object> getDetails() {
        return Map.copyOf(details);
    }
    
    /**
     * Add detail to the health check result
     * 
     * @param key detail key
     * @param value detail value
     * @return new health check result with added detail
     */
    public HealthCheckResult withDetail(String key, Object value) {
        Map<String, Object> newDetails = new HashMap<>(this.details);
        newDetails.put(key, value);
        
        if (healthy) {
            return new HealthCheckResult(componentName, checkTime, newDetails);
        } else {
            return new HealthCheckResult(componentName, checkTime, errorMessage, newDetails);
        }
    }
    
    /**
     * Add multiple details to the health check result
     * 
     * @param additionalDetails additional details to add
     * @return new health check result with added details
     */
    public HealthCheckResult withDetails(Map<String, Object> additionalDetails) {
        if (additionalDetails == null || additionalDetails.isEmpty()) {
            return this;
        }
        
        Map<String, Object> newDetails = new HashMap<>(this.details);
        newDetails.putAll(additionalDetails);
        
        if (healthy) {
            return new HealthCheckResult(componentName, checkTime, newDetails);
        } else {
            return new HealthCheckResult(componentName, checkTime, errorMessage, newDetails);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthCheckResult that = (HealthCheckResult) o;
        return healthy == that.healthy &&
               Objects.equals(componentName, that.componentName) &&
               Objects.equals(checkTime, that.checkTime) &&
               Objects.equals(errorMessage, that.errorMessage) &&
               Objects.equals(details, that.details);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(healthy, componentName, checkTime, errorMessage, details);
    }
    
    @Override
    public String toString() {
        return "HealthCheckResult{" +
               "healthy=" + healthy +
               ", componentName='" + componentName + '\'' +
               ", checkTime=" + checkTime +
               ", errorMessage='" + errorMessage + '\'' +
               ", detailsCount=" + details.size() +
               '}';
    }
}