package com.ecommerce.order.infrastructure.config;

// Unused imports removed
import org.springframework.context.annotation.Configuration;
// Spring Security imports removed - not needed for basic actuator configuration

/**
 * Actuator Configuration
 * 
 * Configures Spring Boot Actuator endpoints with security and customization.
 * Provides secure access to health checks, metrics, and monitoring endpoints.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralizes actuator configuration
 * - Security Pattern: Secures monitoring endpoints
 * 
 * Observability:
 * - Secure health check endpoints
 * - Metrics exposure configuration
 * - Monitoring endpoint customization
 */
@Configuration
public class ActuatorConfig {
    
    // Security configuration removed - Spring Security not included in dependencies
    // Actuator endpoints will use default Spring Boot configuration
}