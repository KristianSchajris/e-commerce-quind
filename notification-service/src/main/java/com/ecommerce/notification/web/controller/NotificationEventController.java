package com.ecommerce.notification.web.controller;

import com.ecommerce.notification.domain.event.DomainEvent;
import com.ecommerce.notification.infrastructure.logging.LoggingConstants;
import com.ecommerce.notification.infrastructure.logging.StructuredLogger;
import com.ecommerce.notification.infrastructure.persistence.EventStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Notification Event Sourcing and Audit endpoints
 * 
 * Provides access to the event history of notifications for auditing,
 * delivery tracking, compliance, and debugging purposes.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notification Events", description = "Audit y event sourcing de notificaciones")
public class NotificationEventController {
    
    private final EventStore eventStore;
    private final StructuredLogger logger = new StructuredLogger(NotificationEventController.class);
    
    public NotificationEventController(EventStore eventStore) {
        this.eventStore = eventStore;
    }
    
    /**
     * Get event history for a specific notification (Event Sourcing audit endpoint)
     * 
     * @param notificationId the notification identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events for the notification
     */
    @GetMapping("/{notificationId}/events")
    @Operation(summary = "Historial de eventos de una notificación",
        description = "Devuelve el historial completo de eventos para la notificación indicada")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Eventos recuperados",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DomainEvent.class),
                examples = @ExampleObject(name = "DomainEvents",
                    value = "[\n  {\n    \"eventId\": \"evt-1\",\n    \"aggregateId\": \"NTF-2001\",\n    \"eventType\": \"NotificationCreated\",\n    \"occurredOn\": \"2025-01-10T14:23:00Z\",\n    \"correlationId\": \"corr-abc-123\",\n    \"userId\": \"system\",\n    \"version\": 1,\n    \"orderId\": \"ORD-1001\",\n    \"paymentId\": \"PAY-3001\",\n    \"notificationType\": \"ORDER_CONFIRMED\",\n    \"channel\": \"EMAIL\",\n    \"recipient\": \"jane.doe@example.com\",\n    \"subject\": \"Tu pedido ha sido confirmado\",\n    \"content\": \"Gracias por tu compra...\",\n    \"metadata\": { \"template\": \"order-confirmed\" },\n    \"createdAt\": \"2025-01-10T14:23:00Z\"\n  },\n  {\n    \"eventId\": \"evt-2\",\n    \"aggregateId\": \"NTF-2001\",\n    \"eventType\": \"NotificationSent\",\n    \"occurredOn\": \"2025-01-10T14:23:01Z\",\n    \"correlationId\": \"corr-abc-123\",\n    \"userId\": \"system\",\n    \"version\": 2,\n    \"orderId\": \"ORD-1001\",\n    \"paymentId\": \"PAY-3001\",\n    \"notificationType\": \"ORDER_CONFIRMED\",\n    \"channel\": \"EMAIL\",\n    \"recipient\": \"jane.doe@example.com\",\n    \"externalId\": \"msg-789\",\n    \"provider\": \"SES\",\n    \"sentAt\": \"2025-01-10T14:23:01Z\",\n    \"processingTimeMs\": 325\n  },\n  {\n    \"eventId\": \"evt-3\",\n    \"aggregateId\": \"NTF-2001\",\n    \"eventType\": \"NotificationFailed\",\n    \"occurredOn\": \"2025-01-10T14:23:15Z\",\n    \"correlationId\": \"corr-abc-123\",\n    \"userId\": \"system\",\n    \"version\": 3,\n    \"orderId\": \"ORD-1001\",\n    \"paymentId\": \"PAY-3001\",\n    \"notificationType\": \"ORDER_CONFIRMED\",\n    \"channel\": \"SMS\",\n    \"recipient\": \"+15550101\",\n    \"errorCode\": \"TW-400\",\n    \"errorMessage\": \"Invalid number format\",\n    \"provider\": \"Twilio\",\n    \"attemptNumber\": 1,\n    \"isRetryable\": true,\n    \"failedAt\": \"2025-01-10T14:23:15Z\",\n    \"nextRetryAt\": \"2025-01-10T14:33:15Z\"\n  }\n]")))
    })
    public Flux<DomainEvent> getNotificationEvents(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(name = "ExampleNotificationId", value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Correlation ID", examples = {
                @ExampleObject(name = "ExampleCorrelationId", value = "corr-abc-123")
            }) @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(null, null, notificationId);
        
        logger.logNotificationEvent(
            LoggingConstants.GET_NOTIFICATION,
            LoggingConstants.IN_PROGRESS,
            notificationId,
            null,
            null,
            null,
            "Retrieving event history for notification: {}",
            notificationId
        );
        
        return eventStore.getEvents(notificationId)
            .doOnComplete(() -> {
                logger.logNotificationEvent(
                    LoggingConstants.GET_NOTIFICATION,
                    LoggingConstants.SUCCESS,
                    notificationId,
                    null,
                    null,
                    null,
                    "Event history retrieved for notification: {}",
                    notificationId
                );
            })
            .doOnError(error -> {
                logger.logError(
                    LoggingConstants.GET_NOTIFICATION,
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
     * Get events for a notification after a specific version
     * 
     * @param notificationId the notification identifier
     * @param afterVersion the version after which to retrieve events
     * @param correlationId correlation ID for tracing
     * @return Flux of domain events after the specified version
     */
    @GetMapping("/{notificationId}/events/after/{afterVersion}")
    @Operation(summary = "Eventos después de una versión",
        description = "Devuelve los eventos de la notificación posteriores a la versión indicada")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getNotificationEventsAfterVersion(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Versión inicial", examples = {
                @ExampleObject(value = "2")
            }) @PathVariable Long afterVersion,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.getEventsAfterVersion(notificationId, afterVersion);
    }
    
    /**
     * Get events for all notifications related to an order
     * 
     * @param orderId the order identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of notification events for the order
     */
    @GetMapping("/order/{orderId}/events")
    @Operation(summary = "Eventos por orden", description = "Devuelve eventos de notificaciones asociados a una orden")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getNotificationEventsByOrderId(
            @Parameter(description = "Order ID", examples = {
                @ExampleObject(value = "ORD-1001")
            }) @PathVariable String orderId,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(orderId, null, null);
        
        logger.logNotificationEvent(
            "GET_NOTIFICATIONS_BY_ORDER",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            null,
            null,
            "Retrieving notification events for order: {}",
            orderId
        );
        
        return eventStore.getEventsByOrderId(orderId);
    }
    
    /**
     * Get events for all notifications related to a payment
     * 
     * @param paymentId the payment identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of notification events for the payment
     */
    @GetMapping("/payment/{paymentId}/events")
    @Operation(summary = "Eventos por pago", description = "Devuelve eventos de notificaciones asociados a un pago")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getNotificationEventsByPaymentId(
            @Parameter(description = "Payment ID", examples = {
                @ExampleObject(value = "PAY-3001")
            }) @PathVariable String paymentId,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(null, paymentId, null);
        
        return eventStore.getEventsByPaymentId(paymentId);
    }
    
    /**
     * Get events by notification type for analytics
     * 
     * @param notificationType the notification type
     * @param correlationId correlation ID for tracing
     * @return Flux of notification events of the specified type
     */
    @GetMapping("/type/{notificationType}/events")
    @Operation(summary = "Eventos por tipo", description = "Devuelve eventos de notificaciones por tipo")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getNotificationEventsByType(
            @Parameter(description = "Notification Type", examples = {
                @ExampleObject(value = "ORDER_CONFIRMED")
            }) @PathVariable String notificationType,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logNotificationEvent(
            "GET_NOTIFICATIONS_BY_TYPE",
            LoggingConstants.IN_PROGRESS,
            null,
            notificationType,
            null,
            null,
            "Retrieving notification events by type: {}",
            notificationType
        );
        
        return eventStore.getEventsByNotificationType(notificationType);
    }
    
    /**
     * Get events by delivery channel for analytics
     * 
     * @param channel the delivery channel
     * @param correlationId correlation ID for tracing
     * @return Flux of notification events for the channel
     */
    @GetMapping("/channel/{channel}/events")
    @Operation(summary = "Eventos por canal", description = "Devuelve eventos por canal de entrega")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getNotificationEventsByChannel(
            @Parameter(description = "Channel", examples = {
                @ExampleObject(value = "EMAIL")
            }) @PathVariable String channel,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logNotificationEvent(
            "GET_NOTIFICATIONS_BY_CHANNEL",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            channel,
            null,
            "Retrieving notification events by channel: {}",
            channel
        );
        
        return eventStore.getEventsByChannel(channel);
    }
    
    /**
     * Get the current version of a notification aggregate
     * 
     * @param notificationId the notification identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing the current version
     */
    @GetMapping("/{notificationId}/version")
    @Operation(summary = "Versión actual", description = "Devuelve la versión actual del agregado de notificación")
    @ApiResponse(responseCode = "200", description = "Versión encontrada",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"version\": 7\n}")))
    public Mono<ResponseEntity<NotificationVersionResponse>> getNotificationVersion(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.getLatestVersion(notificationId)
            .map(version -> ResponseEntity.ok(new NotificationVersionResponse(notificationId, version)))
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    /**
     * Get events by correlation ID for cross-notification tracing
     * 
     * @param correlationId the correlation identifier
     * @return Flux of domain events with the given correlation ID
     */
    @GetMapping("/events/correlation/{correlationId}")
    @Operation(summary = "Eventos por correlación", description = "Devuelve eventos por ID de correlación")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class)))
    public Flux<DomainEvent> getEventsByCorrelationId(
            @Parameter(description = "Correlation ID", examples = {
                @ExampleObject(value = "corr-abc-123")
            }) @PathVariable String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logNotificationEvent(
            "GET_EVENTS_BY_CORRELATION",
            LoggingConstants.IN_PROGRESS,
            null,
            null,
            null,
            null,
            "Retrieving notification events by correlation ID: {}",
            correlationId
        );
        
        return eventStore.getEventsByCorrelationId(correlationId);
    }
    
    /**
     * Check if a notification has any events (exists in event store)
     * 
     * @param notificationId the notification identifier
     * @param correlationId correlation ID for tracing
     * @return Mono containing existence status
     */
    @GetMapping("/{notificationId}/exists")
    @Operation(summary = "Existencia en event store", description = "Indica si la notificación tiene eventos")
    @ApiResponse(responseCode = "200", description = "Resultado de existencia",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"exists\": true\n}")))
    public Mono<ResponseEntity<NotificationExistsResponse>> notificationExists(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        return eventStore.hasEvents(notificationId)
            .map(exists -> ResponseEntity.ok(new NotificationExistsResponse(notificationId, exists)))
            .defaultIfEmpty(ResponseEntity.ok(new NotificationExistsResponse(notificationId, false)));
    }
    
    /**
     * Get delivery failure events for troubleshooting
     * 
     * @param notificationId the notification identifier
     * @param correlationId correlation ID for tracing
     * @return Flux of failure events
     */
    @GetMapping("/{notificationId}/failures")
    @Operation(summary = "Eventos de fallo", description = "Devuelve eventos de fallo de entrega")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DomainEvent.class),
            examples = @ExampleObject(name = "NotificationFailedEvent",
                value = "[\n  {\n    \"eventId\": \"evt-3\",\n    \"aggregateId\": \"NTF-2001\",\n    \"eventType\": \"NotificationFailed\",\n    \"occurredOn\": \"2025-01-10T14:23:15Z\",\n    \"correlationId\": \"corr-abc-123\",\n    \"userId\": \"system\",\n    \"version\": 3,\n    \"orderId\": \"ORD-1001\",\n    \"paymentId\": \"PAY-3001\",\n    \"notificationType\": \"ORDER_CONFIRMED\",\n    \"channel\": \"SMS\",\n    \"recipient\": \"+15550101\",\n    \"errorCode\": \"TW-400\",\n    \"errorMessage\": \"Invalid number format\",\n    \"provider\": \"Twilio\",\n    \"attemptNumber\": 1,\n    \"isRetryable\": true,\n    \"failedAt\": \"2025-01-10T14:23:15Z\",\n    \"nextRetryAt\": \"2025-01-10T14:33:15Z\"\n  }\n]")))
    public Flux<DomainEvent> getFailureEvents(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Correlation ID") @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        logger.setCorrelationContext(correlationId, null, null);
        
        logger.logNotificationEvent(
            "GET_FAILURE_EVENTS",
            LoggingConstants.IN_PROGRESS,
            notificationId,
            null,
            null,
            null,
            "Retrieving failure events for notification: {}",
            notificationId
        );
        
        return eventStore.getEvents(notificationId)
            .filter(event -> "NotificationFailed".equals(event.getEventType()));
    }
    
    /**
     * Response DTO for notification version endpoint
     */
    public static class NotificationVersionResponse {
        private final String notificationId;
        private final Long version;
        
        public NotificationVersionResponse(String notificationId, Long version) {
            this.notificationId = notificationId;
            this.version = version;
        }
        
        public String getNotificationId() { return notificationId; }
        public Long getVersion() { return version; }
    }
    
    /**
     * Response DTO for notification existence endpoint
     */
    public static class NotificationExistsResponse {
        private final String notificationId;
        private final boolean exists;
        
        public NotificationExistsResponse(String notificationId, boolean exists) {
            this.notificationId = notificationId;
            this.exists = exists;
        }
        
        public String getNotificationId() { return notificationId; }
        public boolean isExists() { return exists; }
    }
}