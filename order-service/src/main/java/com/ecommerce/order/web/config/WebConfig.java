package com.ecommerce.order.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.config.WebFluxConfigurer;

import java.util.Arrays;

/**
 * Web Configuration
 * 
 * Configures web-related settings for the Order Service.
 * Includes CORS configuration and other web filters.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralized web configuration
 * - Filter Pattern: Request/response processing filters
 * 
 * Web Layer:
 * - Configures CORS policies
 * - Sets up web filters and interceptors
 * - Configures reactive web stack
 */
@Configuration
@EnableWebFlux
public class WebConfig implements WebFluxConfigurer {
    
    /**
     * Configure CORS filter for cross-origin requests
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        
        // Allow specific origins (configure based on your frontend domains)
        corsConfig.setAllowedOriginPatterns(Arrays.asList("*"));
        
        // Allow specific HTTP methods
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        
        // Allow specific headers
        corsConfig.setAllowedHeaders(Arrays.asList(
            "Content-Type", 
            "Authorization", 
            "X-Correlation-ID",
            "X-Requested-With",
            "Accept",
            "Origin"
        ));
        
        // Allow credentials
        corsConfig.setAllowCredentials(true);
        
        // Expose specific headers to the client
        corsConfig.setExposedHeaders(Arrays.asList(
            "X-Correlation-ID",
            "Location"
        ));
        
        // Cache preflight response for 1 hour
        corsConfig.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        
        return new CorsWebFilter(source);
    }
}