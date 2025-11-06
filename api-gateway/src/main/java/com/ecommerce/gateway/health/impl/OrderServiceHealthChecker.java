package com.ecommerce.gateway.health.impl;

import com.ecommerce.gateway.base.AbstractServiceHealthChecker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Order Service Health Checker
 * 
 * Concrete implementation for checking Order Service health.
 * Provides service-specific health checking logic and configuration.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractServiceHealthChecker template
 * - Strategy Pattern: Order service specific health checking strategy
 * 
 * Benefits:
 * - Service-specific health monitoring
 * - Customizable health check parameters
 * - Integration with overall system health
 */
@Component
public class OrderServiceHealthChecker extends AbstractServiceHealthChecker {
    
    @Value("${gateway.services.order.url:http://localhost:8081}")
    private String orderServiceUrl;
    
    @Value("${gateway.services.order.health.timeout:10}")
    private int healthTimeoutSeconds;
    
    @Value("${gateway.services.order.health.path:/actuator/health}")
    private String healthPath;
    
    /**
     * Constructor with WebClient dependency
     * 
     * @param webClient WebClient for making health check requests
     */
    public OrderServiceHealthChecker(WebClient webClient) {
        super(webClient);
    }
    
    @Override
    public String getServiceName() {
        return "order-service";
    }
    
    @Override
    public String getHealthUrl() {
        return orderServiceUrl + healthPath;
    }
    
    @Override
    public Duration getTimeout() {
        return Duration.ofSeconds(healthTimeoutSeconds);
    }
    
    @Override
    public int getPriority() {
        return 10; // High priority for core service
    }
    
    @Override
    public Duration getCheckInterval() {
        return Duration.ofSeconds(30); // Check every 30 seconds
    }
    
    /**
     * Order service specific health logic
     * Checks for database connectivity and message broker status
     */
    @Override
    public boolean isHealthy(java.util.Map<String, Object> healthResponse) {
        if (!super.isHealthy(healthResponse)) {
            return false;
        }
        
        // Check specific components for order service
        Object components = healthResponse.get("components");
        if (components instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> componentsMap = (java.util.Map<String, Object>) components;
            
            // Check database health
            Object db = componentsMap.get("db");
            if (db instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> dbHealth = (java.util.Map<String, Object>) db;
                String dbStatus = (String) dbHealth.get("status");
                if (!"UP".equals(dbStatus)) {
                    logger.warn("Order service database is not healthy: {}", dbStatus);
                    return false;
                }
            }
            
            // Check Redis health (cache)
            Object redis = componentsMap.get("redis");
            if (redis instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> redisHealth = (java.util.Map<String, Object>) redis;
                String redisStatus = (String) redisHealth.get("status");
                if (!"UP".equals(redisStatus)) {
                    logger.warn("Order service Redis is not healthy: {}", redisStatus);
                    // Redis is not critical, so we don't fail the health check
                }
            }
            
            // Check Kafka health (message broker)
            Object kafka = componentsMap.get("kafka");
            if (kafka instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> kafkaHealth = (java.util.Map<String, Object>) kafka;
                String kafkaStatus = (String) kafkaHealth.get("status");
                if (!"UP".equals(kafkaStatus)) {
                    logger.warn("Order service Kafka is not healthy: {}", kafkaStatus);
                    // Kafka issues are critical for order processing
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Order service specific health check headers
     */
    @Override
    public java.util.Map<String, String> getHealthCheckHeaders() {
        java.util.Map<String, String> headers = super.getHealthCheckHeaders();
        headers.put("X-Service-Check", "order-service");
        headers.put("X-Check-Components", "db,redis,kafka");
        return headers;
    }
}