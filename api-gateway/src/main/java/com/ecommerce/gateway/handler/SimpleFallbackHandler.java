package com.ecommerce.gateway.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple Fallback Handler
 * 
 * Provides simple and clean fallback responses when services are unavailable.
 * Implements consistent error response format across all services.
 */
@Component
public class SimpleFallbackHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(SimpleFallbackHandler.class);
    
    /**
     * Handle fallback for any service
     * 
     * @param serviceName name of the service that failed
     * @param correlationId correlation ID for tracing
     * @param exception the exception that triggered the fallback
     * @return standardized error response
     */
    public Mono<ResponseEntity<Map<String, Object>>> handleFallback(
            String serviceName, String correlationId, Throwable exception) {
        
        logger.error("Fallback triggered for service: {} | Correlation-ID: {} | Error: {}", 
            serviceName, correlationId, exception.getMessage());
        
        Map<String, Object> fallbackResponse = new HashMap<>();
        fallbackResponse.put("error", "Service Unavailable");
        fallbackResponse.put("message", "The " + serviceName + " is temporarily unavailable. Please try again later.");
        fallbackResponse.put("service", serviceName);
        fallbackResponse.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        fallbackResponse.put("correlationId", correlationId);
        fallbackResponse.put("timestamp", LocalDateTime.now().toString());
        fallbackResponse.put("fallback", true);
        
        // Add specific error details based on exception type
        if (exception instanceof java.util.concurrent.TimeoutException) {
            fallbackResponse.put("errorType", "TIMEOUT");
            fallbackResponse.put("message", "The " + serviceName + " request timed out. Please try again.");
        } else if (exception instanceof java.net.ConnectException) {
            fallbackResponse.put("errorType", "CONNECTION_ERROR");
            fallbackResponse.put("message", "Unable to connect to " + serviceName + ". Please try again later.");
        } else {
            fallbackResponse.put("errorType", "CIRCUIT_BREAKER");
        }
        
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .header("X-Fallback-Triggered", "true")
            .header("X-Service-Name", serviceName)
            .header("X-Correlation-ID", correlationId)
            .body(fallbackResponse));
    }
}