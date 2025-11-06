package com.ecommerce.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Simple Gateway Configuration
 * 
 * Clean implementation following Spring Cloud Gateway official patterns.
 * Configures routes for all microservices with essential features.
 */
@Configuration
public class GatewayConfig {

    /**
     * Configure routes for all microservices
     * Following Spring Cloud Gateway official documentation patterns
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            
            // Order Service Routes
            .route("order-service", r -> r
                .path("/api/v1/orders/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Request", "true")
                    .addResponseHeader("X-Gateway-Response", "true")
                    .circuitBreaker(config -> config
                        .setName("order-service-cb")
                        .setFallbackUri("forward:/fallback/orders"))
                    .retry(config -> config
                        .setRetries(3)
                        .setBackoff(java.time.Duration.ofMillis(100), 
                                   java.time.Duration.ofMillis(1000), 2, false)))
                .uri("http://localhost:8081"))
            
            // Payment Service Routes
            .route("payment-service", r -> r
                .path("/api/v1/payments/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Request", "true")
                    .addResponseHeader("X-Gateway-Response", "true")
                    .circuitBreaker(config -> config
                        .setName("payment-service-cb")
                        .setFallbackUri("forward:/fallback/payments"))
                    .retry(config -> config
                        .setRetries(2)
                        .setBackoff(java.time.Duration.ofMillis(200), 
                                   java.time.Duration.ofMillis(2000), 2, false)))
                .uri("http://localhost:8082"))
            
            // Notification Service Routes
            .route("notification-service", r -> r
                .path("/api/v1/notifications/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Request", "true")
                    .addResponseHeader("X-Gateway-Response", "true")
                    .circuitBreaker(config -> config
                        .setName("notification-service-cb")
                        .setFallbackUri("forward:/fallback/notifications"))
                    .retry(config -> config
                        .setRetries(2)
                        .setBackoff(java.time.Duration.ofMillis(100), 
                                   java.time.Duration.ofMillis(1000), 2, false)))
                .uri("http://localhost:8083"))
            
            // Health Check Routes
            .route("health-check", r -> r
                .path("/health/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Health-Check", "true")
                    .stripPrefix(1))
                .uri("http://localhost:8081"))
            
            // API Documentation Routes
            .route("api-docs-order", r -> r
                .path("/v3/api-docs/order-service")
                .uri("http://localhost:8081/v3/api-docs"))
            
            .route("api-docs-payment", r -> r
                .path("/v3/api-docs/payment-service")
                .uri("http://localhost:8082/v3/api-docs"))
            
            .route("api-docs-notification", r -> r
                .path("/v3/api-docs/notification-service")
                .uri("http://localhost:8083/v3/api-docs"))
            
            .build();
    }
}