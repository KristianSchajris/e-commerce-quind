package com.ecommerce.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Simple Web Client Configuration
 * 
 * Provides basic configuration for Spring Cloud Gateway components.
 */
@Configuration
public class WebClientConfig {
    
    /**
     * WebClient bean for health checks and service communication
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)) // 1MB buffer
                .build();
    }
    
    /**
     * Key resolver for rate limiting
     * Uses IP address as the key for rate limiting
     */
    @Bean
    @Primary
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String clientIp = "unknown";
            
            // Try to get real IP from headers
            String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                clientIp = xForwardedFor.split(",")[0].trim();
            } else {
                String xRealIp = exchange.getRequest().getHeaders().getFirst("X-Real-IP");
                if (xRealIp != null && !xRealIp.isEmpty()) {
                    clientIp = xRealIp;
                } else {
                    try {
                        var remoteAddress = exchange.getRequest().getRemoteAddress();
                        if (remoteAddress != null && remoteAddress.getAddress() != null) {
                            clientIp = remoteAddress.getAddress().getHostAddress();
                        }
                    } catch (Exception e) {
                        // Keep default "unknown" value
                    }
                }
            }
            
            return Mono.just(clientIp);
        };
    }
}