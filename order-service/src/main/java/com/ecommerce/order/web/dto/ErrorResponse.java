package com.ecommerce.order.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Error Response DTO
 * 
 * Data Transfer Object for error responses.
 * Provides structured error information for API clients.
 * 
 * Design Patterns Applied:
 * - DTO Pattern: Transfers error data to clients
 * - Builder Pattern: Fluent API for error construction
 * 
 * Web Layer:
 * - Part of REST API contract
 * - Handles HTTP error response serialization
 * - Provides consistent error format
 */
public class ErrorResponse {
    
    @JsonProperty("timestamp")
    private Instant timestamp;
    
    @JsonProperty("status")
    private Integer status;
    
    @JsonProperty("error")
    private String error;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("path")
    private String path;
    
    @JsonProperty("correlationId")
    private String correlationId;
    
    @JsonProperty("details")
    private List<ErrorDetail> details;
    
    /**
     * Default constructor for JSON serialization
     */
    public ErrorResponse() {
        this.timestamp = Instant.now();
    }
    
    /**
     * Constructor with basic error information
     */
    public ErrorResponse(Integer status, String error, String message, String path) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
    
    /**
     * Constructor with all fields
     */
    public ErrorResponse(Integer status, String error, String message, String path, 
                        String correlationId, List<ErrorDetail> details) {
        this(status, error, message, path);
        this.correlationId = correlationId;
        this.details = details;
    }
    
    /**
     * Static factory method for validation errors
     */
    public static ErrorResponse validationError(String path, String correlationId, List<ErrorDetail> details) {
        return new ErrorResponse(400, "Validation Failed", "Request validation failed", path, correlationId, details);
    }
    
    /**
     * Static factory method for not found errors
     */
    public static ErrorResponse notFound(String message, String path, String correlationId) {
        return new ErrorResponse(404, "Not Found", message, path, correlationId, null);
    }
    
    /**
     * Static factory method for internal server errors
     */
    public static ErrorResponse internalServerError(String message, String path, String correlationId) {
        return new ErrorResponse(500, "Internal Server Error", message, path, correlationId, null);
    }
    
    /**
     * Static factory method for bad request errors
     */
    public static ErrorResponse badRequest(String message, String path, String correlationId) {
        return new ErrorResponse(400, "Bad Request", message, path, correlationId, null);
    }
    
    // Getters and Setters
    
    public Instant getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getCorrelationId() {
        return correlationId;
    }
    
    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
    
    public List<ErrorDetail> getDetails() {
        return details;
    }
    
    public void setDetails(List<ErrorDetail> details) {
        this.details = details;
    }
    
    /**
     * Error Detail for validation errors
     */
    public static class ErrorDetail {
        
        @JsonProperty("field")
        private String field;
        
        @JsonProperty("rejectedValue")
        private Object rejectedValue;
        
        @JsonProperty("message")
        private String message;
        
        /**
         * Default constructor for JSON serialization
         */
        public ErrorDetail() {
        }
        
        /**
         * Constructor with all fields
         */
        public ErrorDetail(String field, Object rejectedValue, String message) {
            this.field = field;
            this.rejectedValue = rejectedValue;
            this.message = message;
        }
        
        // Getters and Setters
        
        public String getField() {
            return field;
        }
        
        public void setField(String field) {
            this.field = field;
        }
        
        public Object getRejectedValue() {
            return rejectedValue;
        }
        
        public void setRejectedValue(Object rejectedValue) {
            this.rejectedValue = rejectedValue;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}