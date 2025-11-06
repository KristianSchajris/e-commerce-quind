package com.ecommerce.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway Application for E-Commerce Order Management System
 * 
 * Simple and clean Spring Cloud Gateway implementation following official patterns.
 * Provides routing, circuit breaking, rate limiting, and monitoring capabilities.
 * 
 * Features:
 * - Circuit breaker with fallbacks
 * - Retry with exponential backoff
 * - Rate limiting with Redis
 * - Request/response headers
 * - Health check routing
 * - API documentation routing
 * - CORS configuration
 * - Metrics and monitoring
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}