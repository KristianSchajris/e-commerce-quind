package com.ecommerce.notification.web.controller;

import com.ecommerce.notification.application.dto.NotificationQueryResponse;
import com.ecommerce.notification.application.dto.NotificationResponse;
import com.ecommerce.notification.application.dto.SendNotificationRequest;
import com.ecommerce.notification.application.service.NotificationApplicationService;
import com.ecommerce.notification.application.usecase.GetNotificationUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Notification Controller
 * 
 * REST controller for notification management operations.
 * Implements reactive endpoints with proper validation and error handling.
 * 
 * Design Patterns Applied:
 * - Controller Pattern: Handles HTTP requests and responses
 * - Facade Pattern: Provides simplified interface to application layer
 * - Reactive Pattern: Non-blocking request processing
 * 
 * Web Layer:
 * - Exposes REST API endpoints
 * - Handles HTTP protocol concerns
 * - Validates input and formats output
 * - Delegates business logic to application layer
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Notification management operations")
public class NotificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    
    private final NotificationApplicationService notificationApplicationService;
    
    /**
     * Constructor with dependency injection
     */
    public NotificationController(NotificationApplicationService notificationApplicationService) {
        this.notificationApplicationService = Objects.requireNonNull(notificationApplicationService, 
            "Notification application service cannot be null");
    }
    
    /**
     * Send notification request
     */
    @PostMapping
    @Operation(summary = "Send notification", description = "Sends a notification to a recipient")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Notification sending initiated",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationResponse.class),
                examples = @ExampleObject(name = "NotificationResponse",
                    value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"status\": \"SENT\",\n  \"createdAt\": \"2025-01-10T14:23:00\",\n  \"updatedAt\": \"2025-01-10T14:23:01\",\n  \"attemptCount\": 1,\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"channelDeliveries\": [\n    {\n      \"channel\": \"EMAIL\",\n      \"provider\": \"SES\",\n      \"success\": true,\n      \"externalMessageId\": \"msg-789\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"deliveryTimeMs\": 325,\n      \"attemptedAt\": \"2025-01-10T14:23:01\"\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "400", description = "Invalid notification request"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<NotificationResponse>> sendNotification(
            @RequestBody(
                required = true,
                description = "Notification payload",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = SendNotificationRequest.class),
                    examples = @ExampleObject(name = "SendNotificationRequest",
                        value = "{\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"recipientUserId\": \"user-123\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"templateData\": {\n    \"orderId\": \"ORD-1001\",\n    \"customerName\": \"Jane Doe\"\n  },\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"preferredChannels\": [\"EMAIL\", \"SMS\"]\n}")))
            @Valid @org.springframework.web.bind.annotation.RequestBody SendNotificationRequest request) {
        
        logger.info("Received notification sending request for recipient: {}", request.recipientEmail());
        
        return notificationApplicationService.sendNotification(request)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid notification request: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Notification sending failed", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get notification by notification ID
     */
    @GetMapping("/{notificationId}")
    @Operation(summary = "Get notification", description = "Retrieves notification information by notification ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationQueryResponse.class),
                examples = @ExampleObject(name = "NotificationQueryResponse",
                    value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"recipientUserId\": \"user-123\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"templateData\": {\n    \"orderId\": \"ORD-1001\",\n    \"customerName\": \"Jane Doe\"\n  },\n  \"status\": \"DELIVERED\",\n  \"createdAt\": \"2025-01-10T14:23:00\",\n  \"updatedAt\": \"2025-01-10T14:25:00\",\n  \"attemptCount\": 2,\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"attempts\": [\n    {\n      \"attemptId\": \"1\",\n      \"attemptNumber\": 1,\n      \"channel\": \"EMAIL\",\n      \"provider\": \"SES\",\n      \"status\": \"SENT\",\n      \"externalMessageId\": \"msg-789\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"attemptedAt\": \"2025-01-10T14:23:01\",\n      \"deliveredAt\": \"2025-01-10T14:25:00\",\n      \"processingTimeMs\": 325\n    },\n    {\n      \"attemptId\": \"2\",\n      \"attemptNumber\": 1,\n      \"channel\": \"SMS\",\n      \"provider\": \"Twilio\",\n      \"status\": \"FAILED\",\n      \"externalMessageId\": null,\n      \"errorCode\": \"TW-400\",\n      \"errorMessage\": \"Invalid number format\",\n      \"attemptedAt\": \"2025-01-10T14:23:15\",\n      \"deliveredAt\": null,\n      \"processingTimeMs\": 180\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Invalid notification ID")
    })
    public Mono<ResponseEntity<NotificationQueryResponse>> getNotification(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(name = "ExampleNotificationId", value = "NTF-2001")
            }) @PathVariable String notificationId) {
        
        logger.info("Received request to get notification: {}", notificationId);
        
        return notificationApplicationService.getNotification(notificationId)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetNotificationUseCase.NotificationNotFoundException.class, error -> {
                logger.warn("Notification not found: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid notification ID: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Failed to retrieve notification", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get notification by order ID
     */
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get notification by order", description = "Retrieves notification information by order ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationQueryResponse.class),
                examples = @ExampleObject(name = "NotificationQueryResponseByOrder",
                    value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"recipientUserId\": \"user-123\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"templateData\": {\n    \"orderId\": \"ORD-1001\",\n    \"customerName\": \"Jane Doe\"\n  },\n  \"status\": \"DELIVERED\",\n  \"createdAt\": \"2025-01-10T14:23:00\",\n  \"updatedAt\": \"2025-01-10T14:25:00\",\n  \"attemptCount\": 2,\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"attempts\": [\n    {\n      \"attemptId\": \"1\",\n      \"attemptNumber\": 1,\n      \"channel\": \"EMAIL\",\n      \"provider\": \"SES\",\n      \"status\": \"SENT\",\n      \"externalMessageId\": \"msg-789\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"attemptedAt\": \"2025-01-10T14:23:01\",\n      \"deliveredAt\": \"2025-01-10T14:25:00\",\n      \"processingTimeMs\": 325\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Invalid order ID")
    })
    public Mono<ResponseEntity<NotificationQueryResponse>> getNotificationByOrderId(
            @Parameter(description = "Order ID", examples = {
                @ExampleObject(name = "ExampleOrderId", value = "ORD-1001")
            }) @PathVariable String orderId) {
        
        logger.info("Received request to get notification for order: {}", orderId);
        
        return notificationApplicationService.getNotificationByOrderId(orderId)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetNotificationUseCase.NotificationNotFoundException.class, error -> {
                logger.warn("Notification not found for order: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid order ID: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Failed to retrieve notification for order", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get notification by recipient email
     */
    @GetMapping("/recipient/{recipientEmail}")
    @Operation(summary = "Get notification by recipient", description = "Retrieves notification information by recipient email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationQueryResponse.class),
                examples = @ExampleObject(name = "NotificationQueryResponseByRecipient",
                    value = "{\n  \"notificationId\": \"NTF-2005\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"recipientUserId\": \"user-123\",\n  \"notificationType\": \"ORDER_DELIVERED\",\n  \"subject\": \"Tu pedido ha sido entregado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 fue entregado.\",\n  \"templateData\": {\n    \"orderId\": \"ORD-1001\"\n  },\n  \"status\": \"DELIVERED\",\n  \"createdAt\": \"2025-01-12T10:00:00\",\n  \"updatedAt\": \"2025-01-12T10:05:00\",\n  \"attemptCount\": 1,\n  \"correlationId\": \"corr-def-456\",\n  \"orderId\": \"ORD-1001\",\n  \"attempts\": [\n    {\n      \"attemptId\": \"10\",\n      \"attemptNumber\": 1,\n      \"channel\": \"EMAIL\",\n      \"provider\": \"SES\",\n      \"status\": \"DELIVERED\",\n      \"externalMessageId\": \"msg-999\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"attemptedAt\": \"2025-01-12T10:00:05\",\n      \"deliveredAt\": \"2025-01-12T10:04:00\",\n      \"processingTimeMs\": 240\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Invalid recipient email")
    })
    public Mono<ResponseEntity<NotificationQueryResponse>> getNotificationByRecipientEmail(
            @Parameter(description = "Recipient Email", examples = {
                @ExampleObject(name = "ExampleRecipientEmail", value = "jane.doe@example.com")
            }) @PathVariable String recipientEmail) {
        
        logger.info("Received request to get notification for recipient: {}", recipientEmail);
        
        return notificationApplicationService.getNotificationByRecipientEmail(recipientEmail)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetNotificationUseCase.NotificationNotFoundException.class, error -> {
                logger.warn("Notification not found for recipient: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid recipient email: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Failed to retrieve notification for recipient", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Retry notification for specific channel
     */
    @PostMapping("/{notificationId}/retry/{channel}")
    @Operation(summary = "Retry notification", description = "Retries notification delivery for specific channel")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification retry initiated",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationResponse.class),
                examples = @ExampleObject(name = "NotificationRetryResponse",
                    value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"status\": \"SENT\",\n  \"createdAt\": \"2025-01-10T14:23:00\",\n  \"updatedAt\": \"2025-01-10T14:33:15\",\n  \"attemptCount\": 2,\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"channelDeliveries\": [\n    {\n      \"channel\": \"SMS\",\n      \"provider\": \"Twilio\",\n      \"success\": true,\n      \"externalMessageId\": \"SMS_ABCDEFG1234\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"deliveryTimeMs\": 180,\n      \"attemptedAt\": \"2025-01-10T14:33:15\"\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    public Mono<ResponseEntity<NotificationResponse>> retryNotification(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(name = "ExampleNotificationId", value = "NTF-2001")
            }) @PathVariable String notificationId,
            @Parameter(description = "Delivery Channel", examples = {
                @ExampleObject(name = "ExampleChannel", value = "SMS")
            }) @PathVariable String channel) {
        
        logger.info("Received request to retry notification: {} for channel: {}", notificationId, channel);
        
        return notificationApplicationService.retryNotification(notificationId, channel)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetNotificationUseCase.NotificationNotFoundException.class, error -> {
                logger.warn("Notification not found for retry: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid retry request: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Notification retry failed", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Retry notification for all failed channels
     */
    @PostMapping("/{notificationId}/retry")
    @Operation(summary = "Retry notification all channels", description = "Retries notification delivery for all failed channels")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification retry initiated",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = NotificationResponse.class),
                examples = @ExampleObject(name = "NotificationRetryAllResponse",
                    value = "{\n  \"notificationId\": \"NTF-2001\",\n  \"recipientEmail\": \"jane.doe@example.com\",\n  \"recipientPhone\": \"+1-555-0101\",\n  \"recipientName\": \"Jane Doe\",\n  \"notificationType\": \"ORDER_CONFIRMED\",\n  \"subject\": \"Tu pedido ha sido confirmado\",\n  \"content\": \"Gracias por tu compra. Tu pedido #ORD-1001 está en proceso.\",\n  \"status\": \"SENT\",\n  \"createdAt\": \"2025-01-10T14:23:00\",\n  \"updatedAt\": \"2025-01-10T14:35:00\",\n  \"attemptCount\": 3,\n  \"correlationId\": \"corr-abc-123\",\n  \"orderId\": \"ORD-1001\",\n  \"channelDeliveries\": [\n    {\n      \"channel\": \"EMAIL\",\n      \"provider\": \"SES\",\n      \"success\": true,\n      \"externalMessageId\": \"msg-789\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"deliveryTimeMs\": 325,\n      \"attemptedAt\": \"2025-01-10T14:23:01\"\n    },\n    {\n      \"channel\": \"SMS\",\n      \"provider\": \"Twilio\",\n      \"success\": true,\n      \"externalMessageId\": \"SMS_HIJKLMN5678\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"deliveryTimeMs\": 220,\n      \"attemptedAt\": \"2025-01-10T14:35:00\"\n    }\n  ]\n}"))),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Invalid notification ID")
    })
    public Mono<ResponseEntity<NotificationResponse>> retryNotificationAllChannels(
            @Parameter(description = "Notification ID", examples = {
                @ExampleObject(name = "ExampleNotificationId", value = "NTF-2001")
            }) @PathVariable String notificationId) {
        
        logger.info("Received request to retry notification: {} for all failed channels", notificationId);
        
        return notificationApplicationService.retryNotificationAllChannels(notificationId)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetNotificationUseCase.NotificationNotFoundException.class, error -> {
                logger.warn("Notification not found for retry: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid notification ID for retry: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Notification retry failed", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Checks the health of the notification service")
    @ApiResponse(responseCode = "200", description = "Service is healthy",
        content = @Content(mediaType = "text/plain",
            examples = @ExampleObject(value = "Notification Service is healthy")))
    public Mono<ResponseEntity<String>> health() {
        return Mono.just(ResponseEntity.ok("Notification Service is healthy"));
    }
}