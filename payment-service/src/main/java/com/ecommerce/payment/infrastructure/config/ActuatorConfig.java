package com.ecommerce.payment.infrastructure.config;

import org.springframework.context.annotation.Configuration;

/**
 * Actuator Configuration for Payment Service
 * 
 * Configures Spring Boot Actuator endpoints for management and monitoring.
 * Provides secure access to health checks, metrics, and monitoring endpoints.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralizes actuator configuration
 * - Monitoring Pattern: Enables application observability
 * 
 * Infrastructure Layer:
 * - Provides management endpoints for payment service monitoring
 * - Enables health checks for dependencies and business logic
 * - Exposes metrics for performance monitoring
 * 
 * Note: Actuator endpoints are configured via application.yml properties.
 * This configuration class serves as a placeholder for future customizations
 * such as custom health indicators, info contributors, or endpoint security.
 */
@Configuration
public class ActuatorConfig {
    
    // Actuator endpoints are configured via application.yml properties:
    // - management.endpoints.web.exposure.include: health,info,metrics,prometheus
    // - management.endpoint.health.show-details: always
    // - management.metrics.export.prometheus.enabled: true
    
    // Future enhancements can include:
    // - Custom health indicators for payment gateways
    // - Custom info contributors for payment service metadata
    // - Security configuration for sensitive endpoints
    // - Custom metrics for business-specific measurements
}