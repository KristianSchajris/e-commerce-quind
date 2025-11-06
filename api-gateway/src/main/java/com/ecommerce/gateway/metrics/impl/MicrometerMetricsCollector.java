package com.ecommerce.gateway.metrics.impl;

import com.ecommerce.gateway.base.MetricsCollector;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Micrometer Metrics Collector Implementation
 * 
 * Concrete implementation using Micrometer for metrics collection.
 * Provides comprehensive metrics for API Gateway operations.
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Micrometer-specific metrics collection strategy
 * - Observer Pattern: Observes gateway operations for metrics
 * - Facade Pattern: Simplifies metrics collection interface
 * 
 * Benefits:
 * - Integration with Micrometer ecosystem
 * - Prometheus metrics export
 * - Comprehensive gateway observability
 * - Performance monitoring
 */
@Component
public class MicrometerMetricsCollector implements MetricsCollector {
    
    private final MeterRegistry meterRegistry;
    
    // Counters
    private final Counter totalRequestsCounter;
    private final Map<String, Counter> serviceRequestCounters;
    private final Map<String, Counter> serviceErrorCounters;
    private final Map<String, Counter> statusCodeCounters;
    
    // Circuit breaker metrics
    private final Map<String, Counter> circuitBreakerCounters;
    
    // Rate limiting metrics
    private final Counter rateLimitAllowedCounter;
    private final Counter rateLimitRejectedCounter;
    
    // Cache metrics
    private final Map<String, Counter> cacheOperationCounters;
    
    // Authentication metrics
    private final Counter authSuccessCounter;
    private final Counter authFailureCounter;
    
    // Timers
    private final Map<String, Timer> serviceResponseTimers;
    
    // Gauges
    private final AtomicLong activeRequestsGauge;
    private final Map<String, AtomicLong> serviceActiveRequestsGauges;
    
    // Error tracking
    private final Map<String, LongAdder> errorCounters;
    private final LongAdder totalErrors;
    
    /**
     * Constructor with MeterRegistry dependency
     * 
     * @param meterRegistry Micrometer meter registry
     */
    public MicrometerMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize counters
        this.totalRequestsCounter = Counter.builder("gateway.requests.total")
            .description("Total number of requests processed by gateway")
            .register(meterRegistry);
            
        this.serviceRequestCounters = new ConcurrentHashMap<>();
        this.serviceErrorCounters = new ConcurrentHashMap<>();
        this.statusCodeCounters = new ConcurrentHashMap<>();
        this.circuitBreakerCounters = new ConcurrentHashMap<>();
        this.cacheOperationCounters = new ConcurrentHashMap<>();
        
        // Rate limiting counters
        this.rateLimitAllowedCounter = Counter.builder("gateway.rate.limit.allowed")
            .description("Number of requests allowed by rate limiter")
            .register(meterRegistry);
            
        this.rateLimitRejectedCounter = Counter.builder("gateway.rate.limit.rejected")
            .description("Number of requests rejected by rate limiter")
            .register(meterRegistry);
        
        // Authentication counters
        this.authSuccessCounter = Counter.builder("gateway.auth.success")
            .description("Number of successful authentications")
            .register(meterRegistry);
            
        this.authFailureCounter = Counter.builder("gateway.auth.failure")
            .description("Number of failed authentications")
            .register(meterRegistry);
        
        // Initialize timers
        this.serviceResponseTimers = new ConcurrentHashMap<>();
        
        // Initialize gauges
        this.activeRequestsGauge = new AtomicLong(0);
        this.serviceActiveRequestsGauges = new ConcurrentHashMap<>();
        
        Gauge.builder("gateway.requests.active", this.activeRequestsGauge, AtomicLong::get)
            .description("Number of currently active requests")
            .register(meterRegistry);
        
        // Initialize error tracking
        this.errorCounters = new ConcurrentHashMap<>();
        this.totalErrors = new LongAdder();
        
        Gauge.builder("gateway.errors.total", this.totalErrors, LongAdder::sum)
            .description("Total number of gateway errors")
            .register(meterRegistry);
    }
    
    @Override
    public void recordRequest(String serviceName, String method, String path) {
        totalRequestsCounter.increment();
        
        // Service-specific request counter
        serviceRequestCounters.computeIfAbsent(serviceName, name ->
            Counter.builder("gateway.requests.by.service")
                .description("Requests by service")
                .tag("service", name)
                .register(meterRegistry)
        ).increment();
        
        // Method-specific counter
        Counter.builder("gateway.requests.by.method")
            .description("Requests by HTTP method")
            .tag("method", method)
            .register(meterRegistry)
            .increment();
        
        // Increment active requests
        activeRequestsGauge.incrementAndGet();
        serviceActiveRequestsGauges.computeIfAbsent(serviceName, name -> {
            AtomicLong gauge = new AtomicLong(0);
            Gauge.builder("gateway.requests.active.by.service", gauge, AtomicLong::get)
                .description("Active requests by service")
                .tag("service", name)
                .register(meterRegistry);
            return gauge;
        }).incrementAndGet();
    }
    
    @Override
    public void recordResponse(String serviceName, int statusCode, long duration) {
        // Record response time
        serviceResponseTimers.computeIfAbsent(serviceName, name ->
            Timer.builder("gateway.response.time")
                .description("Response time by service")
                .tag("service", name)
                .register(meterRegistry)
        ).record(java.time.Duration.ofMillis(duration));
        
        // Record status code
        String statusGroup = getStatusCodeGroup(statusCode);
        statusCodeCounters.computeIfAbsent(statusGroup, group ->
            Counter.builder("gateway.responses.by.status")
                .description("Responses by status code group")
                .tag("status_group", group)
                .register(meterRegistry)
        ).increment();
        
        // Decrement active requests
        activeRequestsGauge.decrementAndGet();
        AtomicLong serviceGauge = serviceActiveRequestsGauges.get(serviceName);
        if (serviceGauge != null) {
            serviceGauge.decrementAndGet();
        }
    }
    
    @Override
    public void recordError(String serviceName, String errorType) {
        totalErrors.increment();
        
        // Service-specific error counter
        serviceErrorCounters.computeIfAbsent(serviceName, name ->
            Counter.builder("gateway.errors.by.service")
                .description("Errors by service")
                .tag("service", name)
                .register(meterRegistry)
        ).increment();
        
        // Error type counter
        Counter.builder("gateway.errors.by.type")
            .description("Errors by type")
            .tag("error_type", errorType)
            .register(meterRegistry)
            .increment();
        
        // Track in error counters map
        errorCounters.computeIfAbsent(serviceName + ":" + errorType, key -> new LongAdder()).increment();
    }
    
    @Override
    public void recordCircuitBreakerEvent(String serviceName, String event) {
        circuitBreakerCounters.computeIfAbsent(serviceName + ":" + event, key ->
            Counter.builder("gateway.circuit.breaker.events")
                .description("Circuit breaker events")
                .tag("service", serviceName)
                .tag("event", event)
                .register(meterRegistry)
        ).increment();
    }
    
    @Override
    public void recordRateLimitEvent(String clientId, String path, String action) {
        if ("ALLOWED".equals(action)) {
            rateLimitAllowedCounter.increment();
        } else if ("REJECTED".equals(action)) {
            rateLimitRejectedCounter.increment();
        }
        
        // Client-specific rate limit counter
        Counter.builder("gateway.rate.limit.by.client")
            .description("Rate limit events by client")
            .tag("client", clientId)
            .tag("action", action)
            .register(meterRegistry)
            .increment();
    }
    
    @Override
    public void recordCacheOperation(String operation, String key) {
        cacheOperationCounters.computeIfAbsent(operation, op ->
            Counter.builder("gateway.cache.operations")
                .description("Cache operations")
                .tag("operation", op)
                .register(meterRegistry)
        ).increment();
    }
    
    @Override
    public void recordAuthenticationEvent(String result, String reason) {
        if ("SUCCESS".equals(result)) {
            authSuccessCounter.increment();
        } else {
            authFailureCounter.increment();
            
            // Record failure reason
            Counter.builder("gateway.auth.failure.by.reason")
                .description("Authentication failures by reason")
                .tag("reason", reason != null ? reason : "unknown")
                .register(meterRegistry)
                .increment();
        }
    }
    
    @Override
    public Map<String, Object> getMetricsSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        summary.put("totalRequests", totalRequestsCounter.count());
        summary.put("totalErrors", totalErrors.sum());
        summary.put("activeRequests", activeRequestsGauge.get());
        summary.put("rateLimitAllowed", rateLimitAllowedCounter.count());
        summary.put("rateLimitRejected", rateLimitRejectedCounter.count());
        summary.put("authSuccess", authSuccessCounter.count());
        summary.put("authFailure", authFailureCounter.count());
        
        return summary;
    }
    
    @Override
    public Map<String, Object> getServiceMetrics(String serviceName) {
        Map<String, Object> metrics = new HashMap<>();
        
        Counter requestCounter = serviceRequestCounters.get(serviceName);
        if (requestCounter != null) {
            metrics.put("requests", requestCounter.count());
        }
        
        Counter errorCounter = serviceErrorCounters.get(serviceName);
        if (errorCounter != null) {
            metrics.put("errors", errorCounter.count());
        }
        
        Timer responseTimer = serviceResponseTimers.get(serviceName);
        if (responseTimer != null) {
            metrics.put("averageResponseTime", responseTimer.mean(java.util.concurrent.TimeUnit.MILLISECONDS));
            metrics.put("maxResponseTime", responseTimer.max(java.util.concurrent.TimeUnit.MILLISECONDS));
        }
        
        AtomicLong activeGauge = serviceActiveRequestsGauges.get(serviceName);
        if (activeGauge != null) {
            metrics.put("activeRequests", activeGauge.get());
        }
        
        return metrics;
    }
    
    @Override
    public Map<String, Object> getErrorMetrics() {
        Map<String, Object> errorMetrics = new HashMap<>();
        
        errorMetrics.put("totalErrors", totalErrors.sum());
        
        Map<String, Long> errorsByService = new HashMap<>();
        serviceErrorCounters.forEach((service, counter) -> 
            errorsByService.put(service, (long) counter.count()));
        errorMetrics.put("errorsByService", errorsByService);
        
        Map<String, Long> errorsByType = new HashMap<>();
        errorCounters.forEach((key, counter) -> 
            errorsByType.put(key, counter.sum()));
        errorMetrics.put("errorsByType", errorsByType);
        
        return errorMetrics;
    }
    
    @Override
    public Map<String, Object> getPerformanceMetrics() {
        Map<String, Object> performanceMetrics = new HashMap<>();
        
        Map<String, Map<String, Double>> responseTimesByService = new HashMap<>();
        serviceResponseTimers.forEach((service, timer) -> {
            Map<String, Double> timings = new HashMap<>();
            timings.put("mean", timer.mean(java.util.concurrent.TimeUnit.MILLISECONDS));
            timings.put("max", timer.max(java.util.concurrent.TimeUnit.MILLISECONDS));
            timings.put("count", (double) timer.count());
            responseTimesByService.put(service, timings);
        });
        performanceMetrics.put("responseTimesByService", responseTimesByService);
        
        performanceMetrics.put("activeRequests", activeRequestsGauge.get());
        
        return performanceMetrics;
    }
    
    @Override
    public void resetMetrics() {
        // Note: Micrometer doesn't support resetting counters
        // This method is mainly for testing purposes
        activeRequestsGauge.set(0);
        serviceActiveRequestsGauges.values().forEach(gauge -> gauge.set(0));
        totalErrors.reset();
        errorCounters.values().forEach(LongAdder::reset);
    }
    
    /**
     * Get status code group (2xx, 3xx, 4xx, 5xx)
     * 
     * @param statusCode HTTP status code
     * @return status code group
     */
    private String getStatusCodeGroup(int statusCode) {
        if (statusCode >= 200 && statusCode < 300) {
            return "2xx";
        } else if (statusCode >= 300 && statusCode < 400) {
            return "3xx";
        } else if (statusCode >= 400 && statusCode < 500) {
            return "4xx";
        } else if (statusCode >= 500) {
            return "5xx";
        } else {
            return "other";
        }
    }
}