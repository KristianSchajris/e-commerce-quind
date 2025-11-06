package com.ecommerce.gateway.health.impl;

import com.ecommerce.gateway.base.AbstractServiceHealthChecker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Payment Service Health Checker
 * 
 * Concrete implementation for checking Payment Service health.
 * Provides service-specific health checking logic and configuration.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractServiceHealthChecker template
 * - Strategy Pattern: Payment service specific health checking strategy
 * 
 * Benefits:
 * - Service-specific health monitoring
 * - Payment gateway connectivity checks
 * - Financial system health validation
 */
@Component
public class PaymentServiceHealthChecker extends AbstractServiceHealthChecker {
    
    @Value("${gateway.services.payment.url:http://localhost:8082}")
    private String paymentServiceUrl;
    
    @Value("${gateway.services.payment.health.timeout:15}")
    private int healthTimeoutSeconds;
    
    @Value("${gateway.services.payment.health.path:/actuator/health}")
    private String healthPath;
    
    /**
     * Constructor with WebClient dependency
     * 
     * @param webClient WebClient for making health check requests
     */
    public PaymentServiceHealthChecker(WebClient webClient) {
        super(webClient);
    }
    
    @Override
    public String getServiceName() {
        return "payment-service";
    }
    
    @Override
    public String getHealthUrl() {
        return paymentServiceUrl + healthPath;
    }
    
    @Override
    public Duration getTimeout() {
        return Duration.ofSeconds(healthTimeoutSeconds); // Longer timeout for payment service
    }
    
    @Override
    public int getPriority() {
        return 5; // Highest priority for critical financial service
    }
    
    @Override
    public Duration getCheckInterval() {
        return Duration.ofSeconds(20); // More frequent checks for critical service
    }
    
    /**
     * Payment service specific health logic
     * Checks for database connectivity, payment gateway status, and fraud detection
     */
    @Override
    public boolean isHealthy(java.util.Map<String, Object> healthResponse) {
        if (!super.isHealthy(healthResponse)) {
            return false;
        }
        
        // Check specific components for payment service
        Object components = healthResponse.get("components");
        if (components instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> componentsMap = (java.util.Map<String, Object>) components;
            
            // Check database health (critical for payment records)
            Object db = componentsMap.get("db");
            if (db instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> dbHealth = (java.util.Map<String, Object>) db;
                String dbStatus = (String) dbHealth.get("status");
                if (!"UP".equals(dbStatus)) {
                    logger.error("Payment service database is not healthy: {}", dbStatus);
                    return false; // Database is critical for payments
                }
            }
            
            // Check payment gateway connectivity
            Object paymentGateway = componentsMap.get("paymentGateway");
            if (paymentGateway instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> gatewayHealth = (java.util.Map<String, Object>) paymentGateway;
                String gatewayStatus = (String) gatewayHealth.get("status");
                if (!"UP".equals(gatewayStatus)) {
                    logger.error("Payment gateway is not healthy: {}", gatewayStatus);
                    return false; // Payment gateway is critical
                }
            }
            
            // Check fraud detection service
            Object fraudDetection = componentsMap.get("fraudDetection");
            if (fraudDetection instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> fraudHealth = (java.util.Map<String, Object>) fraudDetection;
                String fraudStatus = (String) fraudHealth.get("status");
                if (!"UP".equals(fraudStatus)) {
                    logger.warn("Fraud detection service is not healthy: {}", fraudStatus);
                    // Fraud detection issues are serious but not blocking
                }
            }
            
            // Check encryption service
            Object encryption = componentsMap.get("encryption");
            if (encryption instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> encryptionHealth = (java.util.Map<String, Object>) encryption;
                String encryptionStatus = (String) encryptionHealth.get("status");
                if (!"UP".equals(encryptionStatus)) {
                    logger.error("Encryption service is not healthy: {}", encryptionStatus);
                    return false; // Encryption is critical for payment security
                }
            }
        }
        
        return true;
    }
    
    /**
     * Payment service specific health check headers
     */
    @Override
    public java.util.Map<String, String> getHealthCheckHeaders() {
        java.util.Map<String, String> headers = super.getHealthCheckHeaders();
        headers.put("X-Service-Check", "payment-service");
        headers.put("X-Check-Components", "db,paymentGateway,fraudDetection,encryption");
        headers.put("X-Security-Level", "high");
        return headers;
    }
    
    /**
     * Payment service requires more detailed error handling
     */
    @Override
    public java.util.Map<String, Object> handleHealthCheckFailure(Throwable error) {
        java.util.Map<String, Object> result = super.handleHealthCheckFailure(error);
        
        // Add payment-specific error context
        result.put("impact", "Payment processing may be affected");
        result.put("severity", "CRITICAL");
        result.put("recommendation", "Check payment gateway connectivity and database status");
        
        return result;
    }
}