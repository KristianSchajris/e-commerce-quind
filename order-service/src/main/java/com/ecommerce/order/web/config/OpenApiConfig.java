package com.ecommerce.order.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI Configuration
 * 
 * Configures OpenAPI documentation for the Order Service REST API.
 * Provides comprehensive API documentation with examples and schemas.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralized configuration setup
 * - Builder Pattern: Fluent API for OpenAPI configuration
 * 
 * Web Layer:
 * - Configures API documentation
 * - Provides interactive API explorer
 * - Documents all endpoints and schemas
 */
@Configuration
public class OpenApiConfig {
    
    /**
     * Configure OpenAPI documentation
     */
    @Bean
    public OpenAPI orderServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Order Service API")
                .description("E-commerce Order Management Service - Reactive REST API for order operations")
                .version("1.0.0")
                .contact(new Contact()
                    .name("E-commerce Team")
                    .email("team@ecommerce.com")
                    .url("https://ecommerce.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8081")
                    .description("Development server"),
                new Server()
                    .url("https://api.ecommerce.com")
                    .description("Production server")
            ));
    }
}