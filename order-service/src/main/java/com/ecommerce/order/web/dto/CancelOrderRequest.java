package com.ecommerce.order.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cancel Order Request DTO
 * 
 * Data Transfer Object for order cancellation requests.
 * Contains validation annotations for input validation.
 * 
 * Design Patterns Applied:
 * - DTO Pattern: Transfers data between web and application layers
 * - Validation Pattern: Input validation with Bean Validation
 * 
 * Web Layer:
 * - Part of REST API contract
 * - Handles HTTP request deserialization
 * - Validates cancellation data
 */
public class CancelOrderRequest {
    
    @NotBlank(message = "Cancellation reason is required")
    @Size(min = 5, max = 500, message = "Cancellation reason must be between 5 and 500 characters")
    @JsonProperty("reason")
    private String reason;
    
    /**
     * Default constructor for JSON deserialization
     */
    public CancelOrderRequest() {
    }
    
    /**
     * Constructor with reason
     */
    public CancelOrderRequest(String reason) {
        this.reason = reason;
    }
    
    // Getters and Setters
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}