package com.ecommerce.gateway.fallback.impl;

import com.ecommerce.gateway.base.FallbackHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Default Fallback Handler Implementation
 * 
 * Provides standardized fallback responses when microservices are unavailable.
 * Implements Circuit Breaker pattern for graceful system degradation.
 * 
 * Design Patterns Applied:
 * - Circuit Breaker Pattern: Handles service unavailability
 * - Fallback Pattern: Provides alternative responses
 * - Template Method Pattern: Standardized fallback processing
 * 
 * Benefits:
 * - Consistent error responses
 * - Graceful service degradation
 * - Improved user experience during outages
 * - Centralized fallback logic
 */
@Component
public class DefaultFallbackHandler implements FallbackHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(DefaultFallbackHandler.class);
    
    // Service-specific fallback messages
    private static final Map<String, String> SERVICE_MESSAGES = Map.of(
        "order-service", "Order processing is temporarily unavailable. Your request has been queued and will be processed shortly.",
        "payment-service", "Payment processing is temporarily unavailable. Please try again in a few minutes. No charges have been made.",
        "notification-service", "Notification service is temporarily unavailable. You may not receive immediate notifications, but your actions have been processed.",
        "unknown", "The requested service is temporarily unavailable. Please try again later."
    );
    
    // Service-specific HTTP status codes
    private static final Map<String, HttpStatus> SERVICE_STATUS_CODES = Map.of(
        "order-service", HttpStatus.SERVICE_UNAVAILABLE,
        "payment-service", HttpStatus.SERVICE_UNAVAILABLE,
        "notification-service", HttpStatus.ACCEPTED, // Less critical, so 202 instead of 503
        "unknown", HttpStatus.SERVICE_UNAVAILABLE
    );
    
    @Override
    public Mono<ResponseEntity<Map<String, Object>>> handleFallback(String serviceName, 
                                                                   String correlationId, 
                                                                   Throwable error) {
        logger.warn("Fallback triggered for service: {} | Correlation-ID: {} | Error: {}", 
            serviceName, correlationId, error.getMessage());
        
        // Determine appropriate response based on service and error type
        HttpStatus statusCode = determineStatusCode(serviceName, error);
        String message = determineMessage(serviceName, error);
        Map<String, Object> additionalInfo = createAdditionalInfo(serviceName, error);
        
        Map<String, Object> response = createFallbackResponse(
            serviceName, 
            correlationId, 
            message, 
            statusCode.value(), 
            additionalInfo
        );
        
        return Mono.just(ResponseEntity.status(statusCode).body(response));
    }
    
    @Override
    public Map<String, Object> createFallbackResponse(String serviceName, 
                                                     String correlationId, 
                                                     String message) {
        return createFallbackResponse(serviceName, correlationId, message, 503, Map.of());
    }
    
    @Override
    public Map<String, Object> createFallbackResponse(String serviceName, 
                                                     String correlationId, 
                                                     String message, 
                                                     int statusCode, 
                                                     Map<String, Object> additionalInfo) {
        Map<String, Object> response = new HashMap<>();
        
        // Standard error fields
        response.put("error", "Service Unavailable");
        response.put("message", message);
        response.put("service", serviceName);
        response.put("status", statusCode);
        response.put("timestamp", Instant.now().toString());
        response.put("correlationId", correlationId != null ? correlationId : "unknown");
        
        // Add retry information
        Integer retryAfter = getRetryAfterSeconds(null);
        if (retryAfter != null) {
            response.put("retryAfter", retryAfter + " seconds");
        }
        
        // Add service-specific guidance
        response.put("guidance", getServiceGuidance(serviceName));
        
        // Add additional information if provided
        if (additionalInfo != null && !additionalInfo.isEmpty()) {
            response.putAll(additionalInfo);
        }
        
        return response;
    }
    
    @Override
    public Integer getRetryAfterSeconds(Throwable error) {
        if (error instanceof java.util.concurrent.TimeoutException) {
            return 30; // Shorter retry for timeouts
        } else if (error instanceof java.net.ConnectException) {
            return 120; // Longer retry for connection issues
        } else {
            return 60; // Default retry interval
        }
    }
    
    /**
     * Determine appropriate HTTP status code based on service and error
     * 
     * @param serviceName name of the service
     * @param error the error that occurred
     * @return appropriate HTTP status code
     */
    private HttpStatus determineStatusCode(String serviceName, Throwable error) {
        // Check for specific error types
        if (error instanceof SecurityException) {
            return HttpStatus.FORBIDDEN;
        } else if (error instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        } else if (error instanceof java.util.concurrent.TimeoutException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        
        // Use service-specific status codes
        return SERVICE_STATUS_CODES.getOrDefault(serviceName, HttpStatus.SERVICE_UNAVAILABLE);
    }
    
    /**
     * Determine appropriate message based on service and error
     * 
     * @param serviceName name of the service
     * @param error the error that occurred
     * @return appropriate error message
     */
    private String determineMessage(String serviceName, Throwable error) {
        // Check for specific error types
        if (error instanceof java.util.concurrent.TimeoutException) {
            return "The service is taking longer than expected to respond. Please try again.";
        } else if (error instanceof java.net.ConnectException) {
            return "Unable to connect to the service. Please try again later.";
        } else if (error instanceof SecurityException) {
            return "Access denied. Please check your credentials.";
        }
        
        // Use service-specific messages
        return SERVICE_MESSAGES.getOrDefault(serviceName, SERVICE_MESSAGES.get("unknown"));
    }
    
    /**
     * Create additional information for the fallback response
     * 
     * @param serviceName name of the service
     * @param error the error that occurred
     * @return additional information map
     */
    private Map<String, Object> createAdditionalInfo(String serviceName, Throwable error) {
        Map<String, Object> info = new HashMap<>();
        
        // Add error classification
        info.put("errorType", error.getClass().getSimpleName());
        
        // Add service-specific information
        switch (serviceName) {
            case "order-service":
                info.put("impact", "Order processing may be delayed");
                info.put("alternatives", "You can check order status later or contact support");
                break;
            case "payment-service":
                info.put("impact", "Payment processing is temporarily unavailable");
                info.put("alternatives", "Please try again or use alternative payment method");
                info.put("assurance", "No charges have been processed");
                break;
            case "notification-service":
                info.put("impact", "Notifications may be delayed");
                info.put("alternatives", "Check your account directly for updates");
                info.put("note", "Your actions have been processed successfully");
                break;
        }
        
        // Add support information
        info.put("support", Map.of(
            "contact", "support@ecommerce.com",
            "documentation", "/docs/troubleshooting",
            "status", "/status"
        ));
        
        return info;
    }
    
    /**
     * Get service-specific guidance for users
     * 
     * @param serviceName name of the service
     * @return user guidance message
     */
    private String getServiceGuidance(String serviceName) {
        return switch (serviceName) {
            case "order-service" -> "You can continue browsing and try placing your order again in a few minutes.";
            case "payment-service" -> "Please verify your payment information and try again. Contact support if the issue persists.";
            case "notification-service" -> "You can check your account directly for any updates or changes.";
            default -> "Please try again later or contact support if the issue persists.";
        };
    }
}