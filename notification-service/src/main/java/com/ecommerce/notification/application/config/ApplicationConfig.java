package com.ecommerce.notification.application.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Application Layer Configuration
 * 
 * Configuration class for the application layer components.
 * Ensures proper component scanning and bean registration.
 */
@Configuration
@ComponentScan(basePackages = {
    "com.ecommerce.notification.application.service",
    "com.ecommerce.notification.application.usecase",
    "com.ecommerce.notification.application.mapper",
    "com.ecommerce.notification.application.eventhandler"
})
public class ApplicationConfig {
    // Configuration class for application layer
    // Additional beans can be defined here if needed
}