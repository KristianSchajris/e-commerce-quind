package com.ecommerce.notification.infrastructure.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Infrastructure Layer Configuration
 * 
 * Configuration class for the infrastructure layer components.
 * Ensures proper component scanning and infrastructure setup.
 */
@Configuration
@ComponentScan(basePackages = {
    "com.ecommerce.notification.infrastructure.persistence",
    "com.ecommerce.notification.infrastructure.provider",
    "com.ecommerce.notification.infrastructure.messaging",
    "com.ecommerce.notification.infrastructure.cache",
    "com.ecommerce.notification.infrastructure.health",
    "com.ecommerce.notification.infrastructure.service"
})
public class InfrastructureConfig {
    // Configuration class for infrastructure layer
    // Additional beans can be defined here if needed
}