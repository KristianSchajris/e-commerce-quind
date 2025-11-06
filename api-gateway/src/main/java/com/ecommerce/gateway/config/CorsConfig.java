package com.ecommerce.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * CORS Configuration
 * 
 * Configures Cross-Origin Resource Sharing (CORS) for the API Gateway.
 * Allows frontend applications to access the API from different domains.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralized CORS configuration
 * - Filter Pattern: CORS handling as a web filter
 * 
 * Security:
 * - Cross-origin request handling
 * - Preflight request support
 * - Security header configuration
 */
@Configuration
public class CorsConfig {
    
    /**
     * Configure CORS filter for cross-origin requests
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        
        // Allow specific origins (configure based on your frontend domains)
        corsConfig.setAllowedOriginPatterns(Arrays.asList("*"));
        
        // Allow specific HTTP methods
        corsConfig.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));
        
        // Allow specific headers
        corsConfig.setAllowedHeaders(Arrays.asList(
            "Content-Type", 
            "Authorization", 
            "X-Correlation-ID",
            "X-API-Key",
            "X-Requested-With",
            "Accept",
            "Origin",
            "Cache-Control"
        ));
        
        // Allow credentials (cookies, authorization headers)
        corsConfig.setAllowCredentials(true);
        
        // Expose specific headers to the client
        corsConfig.setExposedHeaders(Arrays.asList(
            "X-Correlation-ID",
            "X-Rate-Limit-Exceeded",
            "Location",
            "X-Gateway-Response"
        ));
        
        // Cache preflight response for 1 hour
        corsConfig.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        
        return new CorsWebFilter(source);
    }
}