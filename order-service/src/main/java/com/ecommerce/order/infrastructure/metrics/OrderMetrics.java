package com.ecommerce.order.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Order Metrics
 * 
 * Custom business metrics for order processing operations.
 * Provides detailed metrics for monitoring and alerting.
 * 
 * Design Patterns Applied:
 * - Metrics Pattern: Collects and exposes business metrics
 * - Observer Pattern: Observes business operations and records metrics
 * 
 * Observability:
 * - Business operation metrics
 * - Performance monitoring
 * - Error rate tracking
 */
@Component
public class OrderMetrics {
    
    // Counters for business operations
    private final Counter ordersCreatedCounter;
    private final Counter ordersConfirmedCounter;
    private final Counter ordersCancelledCounter;
    private final Counter ordersFailedCounter;
    private final Counter orderEventsPublishedCounter;
    private final Counter orderEventsFailedCounter;
    
    // Timers for performance monitoring
    private final Timer orderCreationTimer;
    private final Timer orderCancellationTimer;
    private final Timer eventPublishingTimer;
    private final Timer databaseOperationTimer;
    private final Timer cacheOperationTimer;
    
    // Gauges for current state
    private final AtomicLong activeOrdersGauge;
    private final AtomicLong pendingOrdersGauge;
    private final AtomicLong processingOrdersGauge;
    
    // Error tracking
    private final LongAdder totalErrors;
    private final LongAdder databaseErrors;
    private final LongAdder cacheErrors;
    private final LongAdder eventPublishingErrors;
    
    /**
     * Constructor with dependency injection
     * 
     * @param meterRegistry Micrometer meter registry
     */
    public OrderMetrics(MeterRegistry meterRegistry) {
        // Initialize counters
        this.ordersCreatedCounter = Counter.builder("orders.created")
            .description("Total number of orders created")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.ordersConfirmedCounter = Counter.builder("orders.confirmed")
            .description("Total number of orders confirmed")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.ordersCancelledCounter = Counter.builder("orders.cancelled")
            .description("Total number of orders cancelled")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.ordersFailedCounter = Counter.builder("orders.failed")
            .description("Total number of orders that failed")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.orderEventsPublishedCounter = Counter.builder("order.events.published")
            .description("Total number of order events published")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.orderEventsFailedCounter = Counter.builder("order.events.failed")
            .description("Total number of order events that failed to publish")
            .tag("service", "order-service")
            .register(meterRegistry);
        
        // Initialize timers
        this.orderCreationTimer = Timer.builder("orders.creation.duration")
            .description("Time taken to create an order")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.orderCancellationTimer = Timer.builder("orders.cancellation.duration")
            .description("Time taken to cancel an order")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.eventPublishingTimer = Timer.builder("events.publishing.duration")
            .description("Time taken to publish events")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.databaseOperationTimer = Timer.builder("database.operation.duration")
            .description("Time taken for database operations")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.cacheOperationTimer = Timer.builder("cache.operation.duration")
            .description("Time taken for cache operations")
            .tag("service", "order-service")
            .register(meterRegistry);
        
        // Initialize gauges
        this.activeOrdersGauge = new AtomicLong(0);
        this.pendingOrdersGauge = new AtomicLong(0);
        this.processingOrdersGauge = new AtomicLong(0);
        
        Gauge.builder("orders.active", this.activeOrdersGauge, AtomicLong::get)
            .description("Current number of active orders")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        Gauge.builder("orders.pending", this.pendingOrdersGauge, AtomicLong::get)
            .description("Current number of pending orders")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        Gauge.builder("orders.processing", this.processingOrdersGauge, AtomicLong::get)
            .description("Current number of orders being processed")
            .tag("service", "order-service")
            .register(meterRegistry);
        
        // Initialize error tracking
        this.totalErrors = new LongAdder();
        this.databaseErrors = new LongAdder();
        this.cacheErrors = new LongAdder();
        this.eventPublishingErrors = new LongAdder();
        
        Gauge.builder("errors.total", this.totalErrors, LongAdder::sum)
            .description("Total number of errors")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        Gauge.builder("errors.database", this.databaseErrors, LongAdder::sum)
            .description("Total number of database errors")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        Gauge.builder("errors.cache", this.cacheErrors, LongAdder::sum)
            .description("Total number of cache errors")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        Gauge.builder("errors.events", this.eventPublishingErrors, LongAdder::sum)
            .description("Total number of event publishing errors")
            .tag("service", "order-service")
            .register(meterRegistry);
    }
    
    // Counter methods
    public void incrementOrdersCreated() {
        ordersCreatedCounter.increment();
    }
    
    public void incrementOrdersConfirmed() {
        ordersConfirmedCounter.increment();
    }
    
    public void incrementOrdersCancelled() {
        ordersCancelledCounter.increment();
    }
    
    public void incrementOrdersFailed() {
        ordersFailedCounter.increment();
    }
    
    public void incrementOrderEventsPublished() {
        orderEventsPublishedCounter.increment();
    }
    
    public void incrementOrderEventsFailed() {
        orderEventsFailedCounter.increment();
    }
    
    // Timer methods
    public Timer.Sample startOrderCreationTimer() {
        return Timer.start();
    }
    
    public void recordOrderCreationTime(Timer.Sample sample) {
        sample.stop(orderCreationTimer);
    }
    
    public Timer.Sample startOrderCancellationTimer() {
        return Timer.start();
    }
    
    public void recordOrderCancellationTime(Timer.Sample sample) {
        sample.stop(orderCancellationTimer);
    }
    
    public Timer.Sample startEventPublishingTimer() {
        return Timer.start();
    }
    
    public void recordEventPublishingTime(Timer.Sample sample) {
        sample.stop(eventPublishingTimer);
    }
    
    public Timer.Sample startDatabaseOperationTimer() {
        return Timer.start();
    }
    
    public void recordDatabaseOperationTime(Timer.Sample sample) {
        sample.stop(databaseOperationTimer);
    }
    
    public Timer.Sample startCacheOperationTimer() {
        return Timer.start();
    }
    
    public void recordCacheOperationTime(Timer.Sample sample) {
        sample.stop(cacheOperationTimer);
    }
    
    // Gauge methods
    public void setActiveOrders(long count) {
        activeOrdersGauge.set(count);
    }
    
    public void setPendingOrders(long count) {
        pendingOrdersGauge.set(count);
    }
    
    public void setProcessingOrders(long count) {
        processingOrdersGauge.set(count);
    }
    
    public void incrementActiveOrders() {
        activeOrdersGauge.incrementAndGet();
    }
    
    public void decrementActiveOrders() {
        activeOrdersGauge.decrementAndGet();
    }
    
    public void incrementPendingOrders() {
        pendingOrdersGauge.incrementAndGet();
    }
    
    public void decrementPendingOrders() {
        pendingOrdersGauge.decrementAndGet();
    }
    
    public void incrementProcessingOrders() {
        processingOrdersGauge.incrementAndGet();
    }
    
    public void decrementProcessingOrders() {
        processingOrdersGauge.decrementAndGet();
    }
    
    // Error tracking methods
    public void recordError() {
        totalErrors.increment();
    }
    
    public void recordDatabaseError() {
        totalErrors.increment();
        databaseErrors.increment();
    }
    
    public void recordCacheError() {
        totalErrors.increment();
        cacheErrors.increment();
    }
    
    public void recordEventPublishingError() {
        totalErrors.increment();
        eventPublishingErrors.increment();
    }
    
    // Utility methods for getting current values
    public long getTotalErrors() {
        return totalErrors.sum();
    }
    
    public long getDatabaseErrors() {
        return databaseErrors.sum();
    }
    
    public long getCacheErrors() {
        return cacheErrors.sum();
    }
    
    public long getEventPublishingErrors() {
        return eventPublishingErrors.sum();
    }
    
    public long getActiveOrders() {
        return activeOrdersGauge.get();
    }
    
    public long getPendingOrders() {
        return pendingOrdersGauge.get();
    }
    
    public long getProcessingOrders() {
        return processingOrdersGauge.get();
    }
}