package com.ecommerce.gateway.health.impl;

import com.ecommerce.gateway.base.AbstractServiceHealthChecker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Notification Service Health Checker
 * 
 * Concrete implementation for checking Notification Service health.
 * Provides service-specific health checking logic and configuration.
 * 
 * Design Patterns Applied:
 * - Template Method Pattern: Uses AbstractServiceHealthChecker template
 * - Strategy Pattern: Notification service specific health checking strategy
 * 
 * Benefits:
 * - Service-specific health monitoring
 * - Communication channel health validation
 * - Non-critical service graceful degradation
 */
@Component
public class NotificationServiceHealthChecker extends AbstractServiceHealthChecker {
    
    @Value("${gateway.services.notification.url:http://localhost:8083}")
    private String notificationServiceUrl;
    
    @Value("${gateway.services.notification.health.timeout:8}")
    private int healthTimeoutSeconds;
    
    @Value("${gateway.services.notification.health.path:/actuator/health}")
    private String healthPath;
    
    /**
     * Constructor with WebClient dependency
     * 
     * @param webClient WebClient for making health check requests
     */
    public NotificationServiceHealthChecker(WebClient webClient) {
        super(webClient);
    }
    
    @Override
    public String getServiceName() {
        return "notification-service";
    }
    
    @Override
    public String getHealthUrl() {
        return notificationServiceUrl + healthPath;
    }
    
    @Override
    public Duration getTimeout() {
        return Duration.ofSeconds(healthTimeoutSeconds);
    }
    
    @Override
    public int getPriority() {
        return 20; // Lower priority as it's not critical for core business operations
    }
    
    @Override
    public Duration getCheckInterval() {
        return Duration.ofSeconds(45); // Less frequent checks for non-critical service
    }
    
    @Override
    public boolean includeInAggregatedHealth() {
        return false; // Notification service failures shouldn't fail overall health
    }
    
    /**
     * Notification service specific health logic
     * Checks for email, SMS, and push notification channel health
     */
    @Override
    public boolean isHealthy(java.util.Map<String, Object> healthResponse) {
        if (!super.isHealthy(healthResponse)) {
            return false;
        }
        
        // Check specific components for notification service
        Object components = healthResponse.get("components");
        if (components instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> componentsMap = (java.util.Map<String, Object>) components;
            
            // Check database health (for notification history)
            Object db = componentsMap.get("db");
            if (db instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> dbHealth = (java.util.Map<String, Object>) db;
                String dbStatus = (String) dbHealth.get("status");
                if (!"UP".equals(dbStatus)) {
                    logger.warn("Notification service database is not healthy: {}", dbStatus);
                    // Database issues are not critical for notifications
                }
            }
            
            // Check email service
            Object emailService = componentsMap.get("emailService");
            if (emailService instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> emailHealth = (java.util.Map<String, Object>) emailService;
                String emailStatus = (String) emailHealth.get("status");
                if (!"UP".equals(emailStatus)) {
                    logger.warn("Email service is not healthy: {}", emailStatus);
                    // Email issues are not critical, other channels may work
                }
            }
            
            // Check SMS service
            Object smsService = componentsMap.get("smsService");
            if (smsService instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> smsHealth = (java.util.Map<String, Object>) smsService;
                String smsStatus = (String) smsHealth.get("status");
                if (!"UP".equals(smsStatus)) {
                    logger.warn("SMS service is not healthy: {}", smsStatus);
                    // SMS issues are not critical, other channels may work
                }
            }
            
            // Check push notification service
            Object pushService = componentsMap.get("pushService");
            if (pushService instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> pushHealth = (java.util.Map<String, Object>) pushService;
                String pushStatus = (String) pushHealth.get("status");
                if (!"UP".equals(pushStatus)) {
                    logger.warn("Push notification service is not healthy: {}", pushStatus);
                    // Push notification issues are not critical
                }
            }
            
            // Check message queue health
            Object messageQueue = componentsMap.get("messageQueue");
            if (messageQueue instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> queueHealth = (java.util.Map<String, Object>) messageQueue;
                String queueStatus = (String) queueHealth.get("status");
                if (!"UP".equals(queueStatus)) {
                    logger.warn("Message queue is not healthy: {}", queueStatus);
                    // Message queue issues affect notification delivery
                }
            }
        }
        
        // Notification service is considered healthy even if some channels are down
        // as long as the main service is responding
        return true;
    }
    
    /**
     * Notification service specific health check headers
     */
    @Override
    public java.util.Map<String, String> getHealthCheckHeaders() {
        java.util.Map<String, String> headers = super.getHealthCheckHeaders();
        headers.put("X-Service-Check", "notification-service");
        headers.put("X-Check-Components", "db,emailService,smsService,pushService,messageQueue");
        headers.put("X-Criticality", "low");
        return headers;
    }
    
    /**
     * Notification service specific error handling
     */
    @Override
    public java.util.Map<String, Object> handleHealthCheckFailure(Throwable error) {
        java.util.Map<String, Object> result = super.handleHealthCheckFailure(error);
        
        // Add notification-specific error context
        result.put("impact", "Notifications may be delayed or unavailable");
        result.put("severity", "LOW");
        result.put("recommendation", "Check notification channels and message queue status");
        result.put("gracefulDegradation", "Core business operations continue normally");
        
        return result;
    }
}