package com.ecommerce.gateway.health;

import com.ecommerce.gateway.base.ServiceHealthChecker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Services Health Indicator
 * 
 * Aggregates health status from all downstream microservices using ServiceHealthChecker implementations.
 * Provides overall system health from the API Gateway perspective.
 * 
 * Design Patterns Applied:
 * - Health Check Pattern: Aggregates downstream service health
 * - Strategy Pattern: Uses different ServiceHealthChecker implementations
 * - Circuit Breaker Pattern: Handles service unavailability gracefully
 * - Composite Pattern: Combines multiple health checkers
 * 
 * Observability:
 * - Downstream service health monitoring
 * - System-wide health aggregation
 * - Service availability tracking
 * - Priority-based health checking
 */
@Component
public class ServicesHealthIndicator {
    
    private static final Logger logger = LoggerFactory.getLogger(ServicesHealthIndicator.class);
    private static final Duration OVERALL_HEALTH_CHECK_TIMEOUT = Duration.ofSeconds(15);
    
    @Autowired
    private List<ServiceHealthChecker> healthCheckers;
    
    /**
     * Check health of all services using registered health checkers
     * 
     * @return aggregated health status
     */
    public Mono<Map<String, Object>> checkAllServicesHealth() {
        if (healthCheckers == null || healthCheckers.isEmpty()) {
            logger.warn("No health checkers registered");
            return Mono.just(createEmptyHealthResponse());
        }
        
        // Sort health checkers by priority
        List<ServiceHealthChecker> sortedCheckers = healthCheckers.stream()
            .sorted((a, b) -> Integer.compare(a.getPriority(), b.getPriority()))
            .toList();
        
        logger.debug("Checking health of {} services", sortedCheckers.size());
        
        return Flux.fromIterable(sortedCheckers)
            .flatMap(checker -> 
                checker.checkHealth()
                    .doOnSuccess(result -> logger.debug("Health check completed for service: {}", 
                        checker.getServiceName()))
                    .doOnError(error -> logger.error("Health check failed for service: {} | Error: {}", 
                        checker.getServiceName(), error.getMessage()))
                    .onErrorResume(error -> Mono.just(checker.handleHealthCheckFailure(error)))
            )
            .collectList()
            .map(this::aggregateHealthResults)
            .timeout(OVERALL_HEALTH_CHECK_TIMEOUT)
            .onErrorResume(error -> {
                logger.error("Overall health check failed: {}", error.getMessage());
                return Mono.just(createErrorHealthResponse(error));
            });
    }
    
    /**
     * Check health of a specific service
     * 
     * @param serviceName name of the service to check
     * @return service health status
     */
    public Mono<Map<String, Object>> checkServiceHealth(String serviceName) {
        ServiceHealthChecker checker = healthCheckers.stream()
            .filter(hc -> serviceName.equals(hc.getServiceName()))
            .findFirst()
            .orElse(null);
        
        if (checker == null) {
            logger.warn("No health checker found for service: {}", serviceName);
            Map<String, Object> notFound = new HashMap<>();
            notFound.put("service", serviceName);
            notFound.put("status", "UNKNOWN");
            notFound.put("error", "No health checker configured for this service");
            return Mono.just(notFound);
        }
        
        return checker.checkHealth()
            .onErrorResume(error -> Mono.just(checker.handleHealthCheckFailure(error)));
    }
    
    /**
     * Get health summary for all services
     * 
     * @return health summary
     */
    public Mono<Map<String, Object>> getHealthSummary() {
        return checkAllServicesHealth()
            .map(this::createHealthSummary);
    }
    
    /**
     * Aggregate health results from all checkers
     * 
     * @param healthResults list of individual health results
     * @return aggregated health status
     */
    private Map<String, Object> aggregateHealthResults(List<Map<String, Object>> healthResults) {
        Map<String, Object> aggregated = new HashMap<>();
        Map<String, Object> services = new HashMap<>();
        
        boolean overallHealthy = true;
        int totalServices = 0;
        int healthyServices = 0;
        int criticalServicesDown = 0;
        
        for (Map<String, Object> result : healthResults) {
            String serviceName = (String) result.get("service");
            boolean isHealthy = (Boolean) result.getOrDefault("healthy", false);
            
            services.put(serviceName, result);
            totalServices++;
            
            if (isHealthy) {
                healthyServices++;
            } else {
                // Check if this service should be included in overall health
                ServiceHealthChecker checker = getHealthCheckerByName(serviceName);
                if (checker != null && checker.includeInAggregatedHealth()) {
                    overallHealthy = false;
                    criticalServicesDown++;
                }
            }
        }
        
        // Determine overall status
        String overallStatus;
        if (overallHealthy) {
            overallStatus = "UP";
        } else if (criticalServicesDown == totalServices) {
            overallStatus = "DOWN";
        } else {
            overallStatus = "DEGRADED";
        }
        
        aggregated.put("status", overallStatus);
        aggregated.put("services", services);
        aggregated.put("summary", Map.of(
            "total", totalServices,
            "healthy", healthyServices,
            "unhealthy", totalServices - healthyServices,
            "criticalDown", criticalServicesDown
        ));
        aggregated.put("timestamp", java.time.Instant.now().toString());
        
        // Add overall message
        if ("UP".equals(overallStatus)) {
            aggregated.put("message", "All critical services are healthy");
        } else if ("DEGRADED".equals(overallStatus)) {
            aggregated.put("message", "Some services are unhealthy but core functionality is available");
        } else {
            aggregated.put("message", "Critical services are unavailable");
        }
        
        return aggregated;
    }
    
    /**
     * Create health summary from full health results
     * 
     * @param healthResults full health results
     * @return health summary
     */
    private Map<String, Object> createHealthSummary(Map<String, Object> healthResults) {
        Map<String, Object> summary = new HashMap<>();
        
        summary.put("status", healthResults.get("status"));
        summary.put("summary", healthResults.get("summary"));
        summary.put("message", healthResults.get("message"));
        summary.put("timestamp", healthResults.get("timestamp"));
        
        // Add service status summary
        @SuppressWarnings("unchecked")
        Map<String, Object> services = (Map<String, Object>) healthResults.get("services");
        if (services != null) {
            Map<String, String> serviceStatuses = new HashMap<>();
            services.forEach((serviceName, serviceHealth) -> {
                if (serviceHealth instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> healthMap = (Map<String, Object>) serviceHealth;
                    Boolean healthy = (Boolean) healthMap.get("healthy");
                    serviceStatuses.put(serviceName, healthy != null && healthy ? "UP" : "DOWN");
                }
            });
            summary.put("serviceStatuses", serviceStatuses);
        }
        
        return summary;
    }
    
    /**
     * Create empty health response when no checkers are available
     * 
     * @return empty health response
     */
    private Map<String, Object> createEmptyHealthResponse() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UNKNOWN");
        response.put("services", Map.of());
        response.put("message", "No health checkers configured");
        response.put("timestamp", java.time.Instant.now().toString());
        return response;
    }
    
    /**
     * Create error health response
     * 
     * @param error the error that occurred
     * @return error health response
     */
    private Map<String, Object> createErrorHealthResponse(Throwable error) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "DOWN");
        response.put("error", error.getMessage());
        response.put("errorType", error.getClass().getSimpleName());
        response.put("message", "Health check system failure");
        response.put("timestamp", java.time.Instant.now().toString());
        return response;
    }
    
    /**
     * Get health checker by service name
     * 
     * @param serviceName service name
     * @return health checker or null if not found
     */
    private ServiceHealthChecker getHealthCheckerByName(String serviceName) {
        return healthCheckers.stream()
            .filter(checker -> serviceName.equals(checker.getServiceName()))
            .findFirst()
            .orElse(null);
    }
}