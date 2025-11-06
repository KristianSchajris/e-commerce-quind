package com.ecommerce.payment.web.controller;

import com.ecommerce.payment.domain.event.DomainEvent;
import com.ecommerce.payment.infrastructure.logging.LoggingConstants;
import com.ecommerce.payment.infrastructure.logging.StructuredLogger;
import com.ecommerce.payment.infrastructure.persistence.EventStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Payment Event Sourcing and Audit endpoints
 * 
 * Provides access to the event history of payments for auditing,
 * fraud investigation, compliance, and debugging purposes.
 */
@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments Events", description = "Payment event sourcing and audit endpoints")
public class PaymentEventController {
    
    private final EventStore eventStore;
    private final StructuredLogger logger = new StructuredLogger(PaymentEventController.class);
    
    public PaymentEventController(EventStore eventStore) {
        this.eventStore = eventStore;
    }
    
    /**
     * Get event history for a specific payment (Event Sourcing audit endpoint)
     * 
     * @param paymentId the payment identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events for the payment
     */
    @GetMapping("/{paymentId}/events")
    @Operation(
        summary = "Get payment events",
        description = "Retrieves the full event history for a payment",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Events retrieved",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Historial de eventos",
                        value = "[\n  {\n    \"eventType\": \"PaymentInitiated\",\n    \"eventId\": \"evt_1\",\n    \"aggregateId\": \"pay_0001\",\n    \"occurredOn\": \"2025-01-10T14:20:00Z\",\n    \"correlationId\": \"abc-123-def\",\n    \"userId\": \"u-42\",\n    \"version\": 1,\n    \"orderId\": \"ord_1001\",\n    \"amount\": 149.99,\n    \"currency\": \"USD\",\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"customerId\": \"cust_9\",\n    \"initiatedAt\": \"2025-01-10T14:20:00Z\"\n  },\n  {\n    \"eventType\": \"PaymentProcessed\",\n    \"eventId\": \"evt_2\",\n    \"aggregateId\": \"pay_0001\",\n    \"occurredOn\": \"2025-01-10T14:21:10Z\",\n    \"correlationId\": \"abc-123-def\",\n    \"userId\": \"u-42\",\n    \"version\": 2,\n    \"orderId\": \"ord_1001\",\n    \"amount\": 149.99,\n    \"currency\": \"USD\",\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"gatewayTransactionId\": \"gw_7890\",\n    \"gatewayResponse\": \"APPROVED\",\n    \"processedAt\": \"2025-01-10T14:21:10Z\",\n    \"processingTimeMs\": 1200\n  }\n]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getPaymentEvents(
            @Parameter(description = "Payment ID", example = "pay_0001") @PathVariable String paymentId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(null, paymentId);
        
        logger.logPaymentEvent(
            LoggingConstants.GET_PAYMENT,
            LoggingConstants.IN_PROGRESS,
            paymentId,
            null,
            null,
            "Retrieving event history for payment: {}",
            paymentId
        );
        
        return eventStore.getEvents(paymentId)
            .doOnComplete(() -> {
                logger.logPaymentEvent(
                    LoggingConstants.GET_PAYMENT,
                    LoggingConstants.SUCCESS,
                    paymentId,
                    null,
                    null,
                    "Event history retrieved for payment: {}",
                    paymentId
                );
            })
            .doOnError(error -> {
                logger.logError(
                    LoggingConstants.GET_PAYMENT,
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
     * Get events for a payment after a specific version
     * 
     * @param paymentId the payment identifier
     * @param afterVersion the version after which to retrieve events
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events after the specified version
     */
    @GetMapping("/{paymentId}/events/after/{afterVersion}")
    @Operation(
        summary = "Get events after version",
        description = "Retrieves payment events after a specific version",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Events retrieved",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Eventos posteriores a versión",
                        value = "[\n  {\n    \"eventType\": \"PaymentProcessed\",\n    \"eventId\": \"evt_3\",\n    \"aggregateId\": \"pay_0001\",\n    \"occurredOn\": \"2025-01-10T14:22:00Z\",\n    \"correlationId\": \"abc-123-def\",\n    \"userId\": \"u-42\",\n    \"version\": 3,\n    \"orderId\": \"ord_1001\",\n    \"amount\": 149.99,\n    \"currency\": \"USD\",\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"gatewayTransactionId\": \"gw_7890\",\n    \"gatewayResponse\": \"APPROVED\",\n    \"processedAt\": \"2025-01-10T14:22:00Z\",\n    \"processingTimeMs\": 1050\n  }\n]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getPaymentEventsAfterVersion(
            @Parameter(description = "Payment ID", example = "pay_0001") @PathVariable String paymentId,
            @Parameter(description = "After version", example = "2") @PathVariable Long afterVersion,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(null, paymentId);
        
        return eventStore.getEventsAfterVersion(paymentId, afterVersion);
    }
    
    /**
     * Get events for all payments related to an order
     * Useful for order-payment correlation and debugging
     * 
     * @param orderId the order identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of payment events for the order
     */
    @GetMapping("/order/{orderId}/events")
    @Operation(
        summary = "Get payment events by order",
        description = "Retrieves payment events by order ID",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Events retrieved",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Eventos por orden",
                        value = "[\n  {\n    \"eventType\": \"PaymentInitiated\",\n    \"aggregateId\": \"pay_0002\",\n    \"orderId\": \"ord_1001\",\n    \"amount\": 149.99,\n    \"currency\": \"USD\",\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"correlationId\": \"abc-123-def\",\n    \"version\": 1,\n    \"occurredOn\": \"2025-01-10T14:20:00Z\"\n  }\n]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getPaymentEventsByOrderId(
            @Parameter(description = "Order ID", example = "ord_1001") @PathVariable String orderId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(orderId, null);
        
        logger.logPaymentEvent(
            "GET_PAYMENT_BY_ORDER",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            null,
            "Retrieving payment events for order: {}",
            orderId
        );
        
        return eventStore.getEventsByOrderId(orderId)
            .doOnComplete(() -> {
                logger.logPaymentEvent(
                    "GET_PAYMENT_BY_ORDER",
                    LoggingConstants.SUCCESS,
                    null,
                    null,
                    null,
                    "Payment events retrieved for order: {}",
                    orderId
                );
            });
    }
    
    /**
     * Get the current version of a payment aggregate
     * 
     * @param paymentId the payment identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing the current version
     */
    @GetMapping("/{paymentId}/version")
    @Operation(
        summary = "Get payment version",
        description = "Retrieves the latest version for the payment aggregate",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Version returned",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Versión de pago",
                        value = "{\n  \"paymentId\": \"pay_0001\",\n  \"version\": 3\n}"
                    )
                )
            )
        }
    )
    public Mono<ResponseEntity<PaymentVersionResponse>> getPaymentVersion(
            @Parameter(description = "Payment ID", example = "pay_0001") @PathVariable String paymentId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.getLatestVersion(paymentId)
            .map(version -> ResponseEntity.ok(new PaymentVersionResponse(paymentId, version)))
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    /**
     * Get events by correlation ID for cross-payment tracing
     * 
     * @param correlationId the correlation identifier
     * @return Flux of domain events with the given correlation ID
     */
    @GetMapping("/events/correlation/{correlationId}")
    @Operation(
        summary = "Get events by correlation ID",
        description = "Retrieves payment events using a correlation ID",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Events retrieved",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Eventos por correlación",
                        value = "[\n  {\n    \"eventType\": \"PaymentProcessed\",\n    \"aggregateId\": \"pay_0001\",\n    \"orderId\": \"ord_1001\",\n    \"amount\": 149.99,\n    \"currency\": \"USD\",\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"correlationId\": \"abc-123-def\",\n    \"version\": 2,\n    \"occurredOn\": \"2025-01-10T14:21:10Z\"\n  }\n]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getEventsByCorrelationId(
            @Parameter(description = "Correlation ID", example = "abc-123-def") @PathVariable String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logPaymentEvent(
            "GET_EVENTS_BY_CORRELATION",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            null,
            "Retrieving payment events by correlation ID: {}",
            correlationId
        );
        
        return eventStore.getEventsByCorrelationId(correlationId);
    }
    
    /**
     * Check if a payment has any events (exists in event store)
     * 
     * @param paymentId the payment identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing existence status
     */
    @GetMapping("/{paymentId}/exists")
    @Operation(
        summary = "Payment exists",
        description = "Checks if a payment has events (exists in event store)",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Existence returned",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Existe pago",
                        value = "{\n  \"paymentId\": \"pay_0001\",\n  \"exists\": true\n}"
                    )
                )
            )
        }
    )
    public Mono<ResponseEntity<PaymentExistsResponse>> paymentExists(
            @Parameter(description = "Payment ID", example = "pay_0001") @PathVariable String paymentId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.hasEvents(paymentId)
            .map(exists -> ResponseEntity.ok(new PaymentExistsResponse(paymentId, exists)))
            .defaultIfEmpty(ResponseEntity.ok(new PaymentExistsResponse(paymentId, false)));
    }
    
    /**
     * Get fraud-related events for compliance and investigation
     * 
     * @param paymentId the payment identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of fraud-related events
     */
    @GetMapping("/{paymentId}/fraud-events")
    @Operation(
        summary = "Get fraud events",
        description = "Retrieves fraud-related events for a payment",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Fraud events retrieved",
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Eventos de fraude",
                        value = "[\n  {\n    \"eventType\": \"FraudDetected\",\n    \"eventId\": \"evt_9\",\n    \"aggregateId\": \"pay_0003\",\n    \"occurredOn\": \"2025-01-10T14:30:00Z\",\n    \"correlationId\": \"abc-123-def\",\n    \"userId\": \"u-42\",\n    \"version\": 3,\n    \"orderId\": \"ord_1003\",\n    \"amount\": 999.99,\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"riskLevel\": \"HIGH\",\n    \"fraudIndicators\": [\"ip_mismatch\", \"velocity_exceeded\"],\n    \"fraudScore\": \"0.92\",\n    \"actionTaken\": \"REJECTED\",\n    \"detectedAt\": \"2025-01-10T14:30:00Z\"\n  }\n]"
                    )
                )
            )
        }
    )
    public Flux<DomainEvent> getFraudEvents(
            @Parameter(description = "Payment ID", example = "pay_0003") @PathVariable String paymentId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logSecurityEvent(
            "GET_FRAUD_EVENTS",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            "FRAUD_INVESTIGATION",
            "Retrieving fraud events for payment: {}",
            paymentId
        );
        
        return eventStore.getEvents(paymentId)
            .filter(event -> "FraudDetected".equals(event.getEventType()))
            .doOnComplete(() -> {
                logger.logSecurityEvent(
                    "GET_FRAUD_EVENTS",
                    LoggingConstants.SUCCESS,
                    null,
                    null,
                    "FRAUD_INVESTIGATION",
                    "Fraud events retrieved for payment: {}",
                    paymentId
                );
            });
    }
    
    /**
     * Response DTO for payment version endpoint
     */
    public static class PaymentVersionResponse {
        private final String paymentId;
        private final Long version;
        
        public PaymentVersionResponse(String paymentId, Long version) {
            this.paymentId = paymentId;
            this.version = version;
        }
        
        public String getPaymentId() { return paymentId; }
        public Long getVersion() { return version; }
    }
    
    /**
     * Response DTO for payment existence endpoint
     */
    public static class PaymentExistsResponse {
        private final String paymentId;
        private final boolean exists;
        
        public PaymentExistsResponse(String paymentId, boolean exists) {
            this.paymentId = paymentId;
            this.exists = exists;
        }
        
        public String getPaymentId() { return paymentId; }
        public boolean isExists() { return exists; }
    }
}