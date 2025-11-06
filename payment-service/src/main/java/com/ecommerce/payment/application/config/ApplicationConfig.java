package com.ecommerce.payment.application.config;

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
    "com.ecommerce.payment.application.service",
    "com.ecommerce.payment.application.usecase",
    "com.ecommerce.payment.application.mapper",
    "com.ecommerce.payment.application.eventhandler"
})
public class ApplicationConfig {
    // Configuration class for application layer
    // Additional beans can be defined here if needed
}