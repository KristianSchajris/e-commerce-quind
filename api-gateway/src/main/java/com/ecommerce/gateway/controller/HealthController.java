package com.ecommerce.gateway.controller;

import com.ecommerce.gateway.health.ServicesHealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Controller
 * 
 * Provides custom health endpoints for the API Gateway.
 * Offers detailed system health information and readiness/liveness probes.
 * 
 * Design Patterns Applied:
 * - Controller Pattern: Handles health check requests
 * - Facade Pattern: Provides simplified health interface
 * 
 * Observability:
 * - System health overview
 * - Kubernetes readiness/liveness probes
 * - Custom health aggregation
 */
@RestController
@RequestMapping("/health")
public class HealthController {
    
    private final ServicesHealthIndicator servicesHealthIndicator;
    
    /**
     * Constructor with dependency injection
     * 
     * @param servicesHealthIndicator services health indicator
     */
    public HealthController(ServicesHealthIndicator servicesHealthIndicator) {
        this.servicesHealthIndicator = servicesHealthIndicator;
    }
    
    /**
     * Simple health check endpoint
     * 
     * @return basic health status
     */
    @GetMapping
    public Mono<ResponseEntity<Map<String, Object>>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());
        health.put("service", "api-gateway");
        health.put("version", "1.0.0");
        
        return Mono.just(ResponseEntity.ok(health));
    }
    
    /**
     * Readiness probe for Kubernetes
     * 
     * @return readiness status
     */
    @GetMapping("/ready")
    public Mono<ResponseEntity<Map<String, Object>>> readiness() {
        return servicesHealthIndicator.checkAllServicesHealth()
            .map(health -> {
                Map<String, Object> readiness = new HashMap<>();
                readiness.put("status", health.get("status"));
                readiness.put("timestamp", Instant.now());
                readiness.put("checks", health);
                
                boolean isReady = "UP".equals(health.get("status"));
                
                if (isReady) {
                    return ResponseEntity.ok(readiness);
                } else {
                    return ResponseEntity.status(503).body(readiness);
                }
            })
            .onErrorResume(error -> {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("status", "DOWN");
                errorResponse.put("timestamp", Instant.now());
                errorResponse.put("error", error.getMessage());
                
                return Mono.just(ResponseEntity.status(503).body(errorResponse));
            });
    }
    
    /**
     * Liveness probe for Kubernetes
     * 
     * @return liveness status
     */
    @GetMapping("/live")
    public Mono<ResponseEntity<Map<String, Object>>> liveness() {
        // Simple liveness check - if the application is running, it's alive
        Map<String, Object> liveness = new HashMap<>();
        liveness.put("status", "UP");
        liveness.put("timestamp", Instant.now());
        liveness.put("uptime", getUptime());
        
        return Mono.just(ResponseEntity.ok(liveness));
    }
    
    /**
     * Detailed system health with all components
     * 
     * @return detailed health information
     */
    @GetMapping("/detailed")
    public Mono<ResponseEntity<Map<String, Object>>> detailedHealth() {
        return servicesHealthIndicator.checkAllServicesHealth()
            .map(health -> {
                Map<String, Object> detailed = new HashMap<>();
                detailed.put("status", health.get("status"));
                detailed.put("timestamp", Instant.now());
                detailed.put("components", health);
                detailed.put("uptime", getUptime());
                detailed.put("service", "api-gateway");
                detailed.put("version", "1.0.0");
                
                return ResponseEntity.ok(detailed);
            })
            .onErrorResume(error -> {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("status", "DOWN");
                errorResponse.put("timestamp", Instant.now());
                errorResponse.put("error", error.getMessage());
                errorResponse.put("errorType", error.getClass().getSimpleName());
                
                return Mono.just(ResponseEntity.status(503).body(errorResponse));
            });
    }
    
    /**
     * Get application uptime
     * 
     * @return uptime in milliseconds
     */
    private long getUptime() {
        return java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime();
    }
}