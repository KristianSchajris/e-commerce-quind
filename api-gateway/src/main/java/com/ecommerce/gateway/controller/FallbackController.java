package com.ecommerce.gateway.controller;

import com.ecommerce.gateway.handler.SimpleFallbackHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Simple Fallback Controller
 * 
 * Provides clean fallback responses when microservices are unavailable.
 * Uses SimpleFallbackHandler for consistent error responses.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {
    
    private static final Logger logger = LoggerFactory.getLogger(FallbackController.class);
    
    @Autowired
    private SimpleFallbackHandler fallbackHandler;
    
    /**
     * Fallback for Order Service
     */
    @GetMapping("/orders")
    public Mono<ResponseEntity<Map<String, Object>>> orderServiceFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.warn("Order Service fallback triggered | Correlation-ID: {}", correlationId);
        
        // Create a generic service unavailable exception
        RuntimeException serviceUnavailable = new RuntimeException("Order Service circuit breaker activated");
        
        return fallbackHandler.handleFallback("order-service", correlationId, serviceUnavailable);
    }
    
    /**
     * Fallback for Payment Service
     */
    @GetMapping("/payments")
    public Mono<ResponseEntity<Map<String, Object>>> paymentServiceFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.warn("Payment Service fallback triggered | Correlation-ID: {}", correlationId);
        
        // Create a generic service unavailable exception
        RuntimeException serviceUnavailable = new RuntimeException("Payment Service circuit breaker activated");
        
        return fallbackHandler.handleFallback("payment-service", correlationId, serviceUnavailable);
    }
    
    /**
     * Fallback for Notification Service
     */
    @GetMapping("/notifications")
    public Mono<ResponseEntity<Map<String, Object>>> notificationServiceFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.warn("Notification Service fallback triggered | Correlation-ID: {}", correlationId);
        
        // Create a generic service unavailable exception
        RuntimeException serviceUnavailable = new RuntimeException("Notification Service circuit breaker activated");
        
        return fallbackHandler.handleFallback("notification-service", correlationId, serviceUnavailable);
    }
    
    /**
     * General fallback for any service
     */
    @GetMapping("/general")
    public Mono<ResponseEntity<Map<String, Object>>> generalFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.warn("General service fallback triggered | Correlation-ID: {}", correlationId);
        
        // Create a generic service unavailable exception
        RuntimeException serviceUnavailable = new RuntimeException("Service circuit breaker activated");
        
        return fallbackHandler.handleFallback("unknown", correlationId, serviceUnavailable);
    }
    
    /**
     * Timeout fallback - specific for timeout scenarios
     */
    @GetMapping("/timeout")
    public Mono<ResponseEntity<Map<String, Object>>> timeoutFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader(value = "X-Target-Service", required = false) String targetService) {
        
        logger.warn("Timeout fallback triggered for service: {} | Correlation-ID: {}", targetService, correlationId);
        
        // Create a timeout exception
        java.util.concurrent.TimeoutException timeoutException = 
            new java.util.concurrent.TimeoutException("Service request timed out");
        
        String serviceName = targetService != null ? targetService : "unknown";
        return fallbackHandler.handleFallback(serviceName, correlationId, timeoutException);
    }
    
    /**
     * Connection error fallback - specific for connection issues
     */
    @GetMapping("/connection-error")
    public Mono<ResponseEntity<Map<String, Object>>> connectionErrorFallback(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader(value = "X-Target-Service", required = false) String targetService) {
        
        logger.warn("Connection error fallback triggered for service: {} | Correlation-ID: {}", targetService, correlationId);
        
        // Create a connection exception
        java.net.ConnectException connectException = 
            new java.net.ConnectException("Unable to connect to service");
        
        String serviceName = targetService != null ? targetService : "unknown";
        return fallbackHandler.handleFallback(serviceName, correlationId, connectException);
    }
}