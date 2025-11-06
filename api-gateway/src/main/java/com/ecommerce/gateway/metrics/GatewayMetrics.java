package com.ecommerce.gateway.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Gateway Metrics
 * 
 * Custom metrics for API Gateway operations and performance monitoring.
 * Tracks routing, circuit breaker, and rate limiting metrics.
 * 
 * Design Patterns Applied:
 * - Metrics Pattern: Collects and exposes gateway metrics
 * - Observer Pattern: Observes gateway operations
 * 
 * Observability:
 * - Request routing metrics
 * - Circuit breaker status
 * - Rate limiting statistics
 */
@Component
public class GatewayMetrics {
    
    // Request routing counters
    private final Counter totalRequestsCounter;
    private final Counter routedRequestsCounter;
    private final Counter failedRequestsCounter;
    private final Counter circuitBreakerTripsCounter;
    private final Counter rateLimitedRequestsCounter;
    
    // Service-specific counters
    private final Counter orderServiceRequestsCounter;
    private final Counter paymentServiceRequestsCounter;
    private final Counter notificationServiceRequestsCounter;
    
    // Performance timers
    private final Timer requestProcessingTimer;
    private final Timer routingTimer;
    private final Timer circuitBreakerTimer;
    
    // Current state gauges
    private final AtomicLong activeConnectionsGauge;
    private final AtomicLong circuitBreakerOpenGauge;
    private final AtomicLong rateLimitActiveGauge;
    
    // Error tracking
    private final LongAdder totalErrors;
    private final LongAdder routingErrors;
    private final LongAdder timeoutErrors;
    private final LongAdder circuitBreakerErrors;
    
    /**
     * Constructor with dependency injection
     * 
     * @param meterRegistry Micrometer meter registry
     */
    public GatewayMetrics(MeterRegistry meterRegistry) {
        // Initialize request counters
        this.totalRequestsCounter = Counter.builder("gateway.requests.total")
            .description("Total number of requests processed by gateway")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.routedRequestsCounter = Counter.builder("gateway.requests.routed")
            .description("Total number of successfully routed requests")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.failedRequestsCounter = Counter.builder("gateway.requests.failed")
            .description("Total number of failed requests")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.circuitBreakerTripsCounter = Counter.builder("gateway.circuit.breaker.trips")
            .description("Total number of circuit breaker trips")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.rateLimitedRequestsCounter = Counter.builder("gateway.requests.rate.limited")
            .description("Total number of rate limited requests")
            .tag("service", "api-gateway")
            .register(meterRegistry);
        
        // Initialize service-specific counters
        this.orderServiceRequestsCounter = Counter.builder("gateway.requests.by.service")
            .description("Requests routed to order service")
            .tag("service", "api-gateway")
            .tag("target", "order-service")
            .register(meterRegistry);
            
        this.paymentServiceRequestsCounter = Counter.builder("gateway.requests.by.service")
            .description("Requests routed to payment service")
            .tag("service", "api-gateway")
            .tag("target", "payment-service")
            .register(meterRegistry);
            
        this.notificationServiceRequestsCounter = Counter.builder("gateway.requests.by.service")
            .description("Requests routed to notification service")
            .tag("service", "api-gateway")
            .tag("target", "notification-service")
            .register(meterRegistry);
        
        // Initialize timers
        this.requestProcessingTimer = Timer.builder("gateway.request.processing.duration")
            .description("Time taken to process requests")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.routingTimer = Timer.builder("gateway.routing.duration")
            .description("Time taken to route requests")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        this.circuitBreakerTimer = Timer.builder("gateway.circuit.breaker.duration")
            .description("Time spent in circuit breaker operations")
            .tag("service", "api-gateway")
            .register(meterRegistry);
        
        // Initialize gauges
        this.activeConnectionsGauge = new AtomicLong(0);
        this.circuitBreakerOpenGauge = new AtomicLong(0);
        this.rateLimitActiveGauge = new AtomicLong(0);
        
        Gauge.builder("gateway.connections.active", this.activeConnectionsGauge, AtomicLong::get)
            .description("Current number of active connections")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        Gauge.builder("gateway.circuit.breaker.open", this.circuitBreakerOpenGauge, AtomicLong::get)
            .description("Number of open circuit breakers")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        Gauge.builder("gateway.rate.limit.active", this.rateLimitActiveGauge, AtomicLong::get)
            .description("Number of active rate limits")
            .tag("service", "api-gateway")
            .register(meterRegistry);
        
        // Initialize error tracking
        this.totalErrors = new LongAdder();
        this.routingErrors = new LongAdder();
        this.timeoutErrors = new LongAdder();
        this.circuitBreakerErrors = new LongAdder();
        
        Gauge.builder("gateway.errors.total", this.totalErrors, LongAdder::sum)
            .description("Total number of gateway errors")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        Gauge.builder("gateway.errors.routing", this.routingErrors, LongAdder::sum)
            .description("Total number of routing errors")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        Gauge.builder("gateway.errors.timeout", this.timeoutErrors, LongAdder::sum)
            .description("Total number of timeout errors")
            .tag("service", "api-gateway")
            .register(meterRegistry);
            
        Gauge.builder("gateway.errors.circuit.breaker", this.circuitBreakerErrors, LongAdder::sum)
            .description("Total number of circuit breaker errors")
            .tag("service", "api-gateway")
            .register(meterRegistry);
    }
    
    // Counter methods
    public void incrementTotalRequests() {
        totalRequestsCounter.increment();
    }
    
    public void incrementRoutedRequests() {
        routedRequestsCounter.increment();
    }
    
    public void incrementFailedRequests() {
        failedRequestsCounter.increment();
    }
    
    public void incrementCircuitBreakerTrips() {
        circuitBreakerTripsCounter.increment();
    }
    
    public void incrementRateLimitedRequests() {
        rateLimitedRequestsCounter.increment();
    }
    
    public void incrementOrderServiceRequests() {
        orderServiceRequestsCounter.increment();
    }
    
    public void incrementPaymentServiceRequests() {
        paymentServiceRequestsCounter.increment();
    }
    
    public void incrementNotificationServiceRequests() {
        notificationServiceRequestsCounter.increment();
    }
    
    // Timer methods
    public Timer.Sample startRequestProcessingTimer() {
        return Timer.start();
    }
    
    public void recordRequestProcessingTime(Timer.Sample sample) {
        sample.stop(requestProcessingTimer);
    }
    
    public Timer.Sample startRoutingTimer() {
        return Timer.start();
    }
    
    public void recordRoutingTime(Timer.Sample sample) {
        sample.stop(routingTimer);
    }
    
    public Timer.Sample startCircuitBreakerTimer() {
        return Timer.start();
    }
    
    public void recordCircuitBreakerTime(Timer.Sample sample) {
        sample.stop(circuitBreakerTimer);
    }
    
    // Gauge methods
    public void setActiveConnections(long count) {
        activeConnectionsGauge.set(count);
    }
    
    public void incrementActiveConnections() {
        activeConnectionsGauge.incrementAndGet();
    }
    
    public void decrementActiveConnections() {
        activeConnectionsGauge.decrementAndGet();
    }
    
    public void setCircuitBreakerOpen(long count) {
        circuitBreakerOpenGauge.set(count);
    }
    
    public void setRateLimitActive(long count) {
        rateLimitActiveGauge.set(count);
    }
    
    // Error tracking methods
    public void recordError() {
        totalErrors.increment();
    }
    
    public void recordRoutingError() {
        totalErrors.increment();
        routingErrors.increment();
    }
    
    public void recordTimeoutError() {
        totalErrors.increment();
        timeoutErrors.increment();
    }
    
    public void recordCircuitBreakerError() {
        totalErrors.increment();
        circuitBreakerErrors.increment();
    }
    
    // Utility methods
    public long getTotalErrors() {
        return totalErrors.sum();
    }
    
    public long getRoutingErrors() {
        return routingErrors.sum();
    }
    
    public long getTimeoutErrors() {
        return timeoutErrors.sum();
    }
    
    public long getCircuitBreakerErrors() {
        return circuitBreakerErrors.sum();
    }
    
    public long getActiveConnections() {
        return activeConnectionsGauge.get();
    }
}