package com.ecommerce.order.web.controller;

import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.infrastructure.logging.LoggingConstants;
import com.ecommerce.order.infrastructure.logging.StructuredLogger;
import com.ecommerce.order.infrastructure.persistence.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Order Event Sourcing and Audit endpoints
 * 
 * Provides access to the event history of orders for auditing,
 * debugging, and compliance purposes. This implements the audit
 * module requirement using Event Sourcing pattern.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderEventController {
    
    private final EventStore eventStore;
    private final StructuredLogger logger = new StructuredLogger(OrderEventController.class);
    
    public OrderEventController(EventStore eventStore) {
        this.eventStore = eventStore;
    }
    
    /**
     * Get event history for a specific order (Event Sourcing audit endpoint)
     * 
     * @param orderId the order identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events for the order
     */
    @GetMapping("/{orderId}/events")
    @io.swagger.v3.oas.annotations.Operation(
        summary = "Get order events",
        description = "Retrieves the event history for an order",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Event history retrieved",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                        schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = DomainEvent.class)
                    ),
                    examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                        name = "OrderEventsExample",
                        value = "[{\n  \"type\": \"OrderCreated\",\n  \"timestamp\": \"2025-01-01T10:00:00Z\",\n  \"payload\": {\n    \"orderId\": \"9876\",\n    \"customerId\": 123,\n    \"items\": [{\n      \"productId\": 1001,\n      \"quantity\": 2\n    }]\n  }\n},\n{\n  \"type\": \"OrderCancelled\",\n  \"timestamp\": \"2025-01-02T12:00:00Z\",\n  \"payload\": {\n    \"orderId\": \"9876\",\n    \"reason\": \"Customer requested cancellation before shipment\"\n  }\n}]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getOrderEvents(
            @io.swagger.v3.oas.annotations.Parameter(description = "Order ID", example = "9876") @PathVariable String orderId,
            @io.swagger.v3.oas.annotations.Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(orderId, null);
        
        logger.logBusinessEvent(
            LoggingConstants.GET_ORDER,
            LoggingConstants.IN_PROGRESS,
            "Retrieving event history for order: {}",
            orderId
        );
        
        return eventStore.getEvents(orderId)
            .doOnComplete(() -> {
                logger.logBusinessEvent(
                    LoggingConstants.GET_ORDER,
                    LoggingConstants.SUCCESS,
                    "Event history retrieved for order: {}",
                    orderId
                );
            })
            .doOnError(error -> {
                logger.logError(
                    LoggingConstants.GET_ORDER,
                    error.getClass().getSimpleName(),
                    error.getMessage(),
                    error
                );
            })
            .doFinally(signalType -> {
                logger.clearContext();
            });
    }
    
    /**
     * Get events for an order after a specific version
     * Useful for incremental updates and real-time monitoring
     * 
     * @param orderId the order identifier
     * @param afterVersion the version after which to retrieve events
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events after the specified version
     */
    @GetMapping("/{orderId}/events/after/{afterVersion}")
    public Flux<DomainEvent> getOrderEventsAfterVersion(
            @PathVariable String orderId,
            @PathVariable Long afterVersion,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(orderId, null);
        
        logger.logBusinessEvent(
            LoggingConstants.GET_ORDER,
            LoggingConstants.IN_PROGRESS,
            "Retrieving events for order: {} after version: {}",
            orderId,
            afterVersion
        );
        
        return eventStore.getEventsAfterVersion(orderId, afterVersion)
            .doOnComplete(() -> {
                logger.logBusinessEvent(
                    LoggingConstants.GET_ORDER,
                    LoggingConstants.SUCCESS,
                    "Events retrieved for order: {} after version: {}",
                    orderId,
                    afterVersion
                );
            });
    }
    
    /**
     * Get the current version of an order aggregate
     * 
     * @param orderId the order identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing the current version
     */
    @GetMapping("/{orderId}/version")
    @io.swagger.v3.oas.annotations.Operation(
        summary = "Get order version",
        description = "Gets the current version of the order aggregate",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Version retrieved",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = OrderVersionResponse.class),
                    examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                        name = "OrderVersionExample",
                        value = "{\n  \"orderId\": \"9876\",\n  \"version\": 3\n}"
                    )
                )
            )
        }
    )
    public Mono<ResponseEntity<OrderVersionResponse>> getOrderVersion(
            @io.swagger.v3.oas.annotations.Parameter(description = "Order ID", example = "9876") @PathVariable String orderId,
            @io.swagger.v3.oas.annotations.Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.getLatestVersion(orderId)
            .map(version -> ResponseEntity.ok(new OrderVersionResponse(orderId, version)))
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    /**
     * Get events by correlation ID for cross-order tracing
     * Useful for tracking related operations across multiple orders
     * 
     * @param correlationId the correlation identifier
     * @return Flux of domain events with the given correlation ID
     */
    @GetMapping("/events/correlation/{correlationId}")
    public Flux<DomainEvent> getEventsByCorrelationId(@PathVariable String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logBusinessEvent(
            "GET_EVENTS_BY_CORRELATION",
            LoggingConstants.IN_PROGRESS,
            "Retrieving events by correlation ID: {}",
            correlationId
        );
        
        return eventStore.getEventsByCorrelationId(correlationId)
            .doOnComplete(() -> {
                logger.logBusinessEvent(
                    "GET_EVENTS_BY_CORRELATION",
                    LoggingConstants.SUCCESS,
                    "Events retrieved by correlation ID: {}",
                    correlationId
                );
            });
    }
    
    /**
     * Check if an order has any events (exists in event store)
     * 
     * @param orderId the order identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing existence status
     */
    @GetMapping("/{orderId}/exists")
    @io.swagger.v3.oas.annotations.Operation(
        summary = "Order exists",
        description = "Checks whether the order has any events in the event store",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Existence status",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = OrderExistsResponse.class),
                    examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                        name = "OrderExistsExample",
                        value = "{\n  \"orderId\": \"9876\",\n  \"exists\": true\n}"
                    )
                )
            )
        }
    )
    public Mono<ResponseEntity<OrderExistsResponse>> orderExists(
            @io.swagger.v3.oas.annotations.Parameter(description = "Order ID", example = "9876") @PathVariable String orderId,
            @io.swagger.v3.oas.annotations.Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.hasEvents(orderId)
            .map(exists -> ResponseEntity.ok(new OrderExistsResponse(orderId, exists)))
            .defaultIfEmpty(ResponseEntity.ok(new OrderExistsResponse(orderId, false)));
    }
    
    /**
     * Response DTO for order version endpoint
     */
    public static class OrderVersionResponse {
        private final String orderId;
        private final Long version;
        
        public OrderVersionResponse(String orderId, Long version) {
            this.orderId = orderId;
            this.version = version;
        }
        
        public String getOrderId() { return orderId; }
        public Long getVersion() { return version; }
    }
    
    /**
     * Response DTO for order existence endpoint
     */
    public static class OrderExistsResponse {
        private final String orderId;
        private final boolean exists;
        
        public OrderExistsResponse(String orderId, boolean exists) {
            this.orderId = orderId;
            this.exists = exists;
        }
        
        public String getOrderId() { return orderId; }
        public boolean isExists() { return exists; }
    }
}