package com.ecommerce.payment.web.controller;

import com.ecommerce.payment.application.dto.PaymentQueryResponse;
import com.ecommerce.payment.application.dto.PaymentResponse;
import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.application.service.PaymentApplicationService;
import com.ecommerce.payment.application.usecase.GetPaymentUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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
 * Payment Controller
 * 
 * REST controller for payment management operations.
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
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "Payment management operations")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentApplicationService paymentApplicationService;
    
    /**
     * Constructor with dependency injection
     */
    public PaymentController(PaymentApplicationService paymentApplicationService) {
        this.paymentApplicationService = Objects.requireNonNull(paymentApplicationService, 
            "Payment application service cannot be null");
    }
    
    /**
     * Process payment request
     */
    @PostMapping
    @Operation(
        summary = "Process payment",
        description = "Processes a payment request",
        requestBody = @RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "Solicitud de pago válida",
                        value = "{\n  \"orderId\": \"ord_1001\",\n  \"amount\": 149.99,\n  \"currency\": \"USD\",\n  \"paymentMethod\": \"CREDIT_CARD\",\n  \"correlationId\": \"abc-123-def\",\n  \"description\": \"Pago de orden #1001\"\n}"
                    )
                }
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Payment processing initiated",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Respuesta de pago en procesamiento",
                    value = "{\n  \"paymentId\": \"pay_0001\",\n  \"orderId\": \"ord_1001\",\n  \"amount\": 149.99,\n  \"currency\": \"USD\",\n  \"status\": \"PROCESSING\",\n  \"gatewayTransactionId\": null,\n  \"errorCode\": null,\n  \"errorMessage\": null,\n  \"createdAt\": \"2025-01-10T14:20:00\",\n  \"updatedAt\": \"2025-01-10T14:20:00\",\n  \"attemptCount\": 1,\n  \"correlationId\": \"abc-123-def\"\n}"
                )
            )
        ),
        @ApiResponse(responseCode = "400", description = "Invalid payment request"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<PaymentResponse>> processPayment(
            @Valid @RequestBody ProcessPaymentRequest request) {
        
        logger.info("Received payment processing request for order: {}", request.orderId());
        
        return paymentApplicationService.processPayment(request)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid payment request: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Payment processing failed", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get payment by payment ID
     */
    @GetMapping("/{paymentId}")
    @Operation(
        summary = "Get payment",
        description = "Retrieves payment information by payment ID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Payment found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Respuesta de consulta de pago",
                    value = "{\n  \"paymentId\": \"pay_0001\",\n  \"orderId\": \"ord_1001\",\n  \"amount\": 149.99,\n  \"currency\": \"USD\",\n  \"paymentMethod\": \"CREDIT_CARD\",\n  \"status\": \"COMPLETED\",\n  \"gatewayTransactionId\": \"gw_7890\",\n  \"errorCode\": null,\n  \"errorMessage\": null,\n  \"description\": \"Pago exitoso de la orden\",\n  \"createdAt\": \"2025-01-10T14:20:00\",\n  \"updatedAt\": \"2025-01-10T14:22:00\",\n  \"attemptCount\": 1,\n  \"correlationId\": \"abc-123-def\",\n  \"attempts\": [\n    {\n      \"attemptId\": \"att_1\",\n      \"attemptNumber\": 1,\n      \"status\": \"COMPLETED\",\n      \"gatewayTransactionId\": \"gw_7890\",\n      \"errorCode\": null,\n      \"errorMessage\": null,\n      \"attemptedAt\": \"2025-01-10T14:21:00\",\n      \"processingTimeMs\": 1200\n    }\n  ]\n}"
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Payment not found"),
        @ApiResponse(responseCode = "400", description = "Invalid payment ID")
    })
    public Mono<ResponseEntity<PaymentQueryResponse>> getPayment(
            @Parameter(description = "Payment ID", example = "pay_0001") @PathVariable String paymentId) {
        
        logger.info("Received request to get payment: {}", paymentId);
        
        return paymentApplicationService.getPayment(paymentId)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetPaymentUseCase.PaymentNotFoundException.class, error -> {
                logger.warn("Payment not found: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid payment ID: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Failed to retrieve payment", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get payment by order ID
     */
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment by order", description = "Retrieves payment information by order ID")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Payment found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Respuesta de pago por orden",
                    value = "{\n  \"paymentId\": \"pay_0002\",\n  \"orderId\": \"ord_1001\",\n  \"amount\": 149.99,\n  \"currency\": \"USD\",\n  \"paymentMethod\": \"CREDIT_CARD\",\n  \"status\": \"PROCESSING\",\n  \"gatewayTransactionId\": null,\n  \"errorCode\": null,\n  \"errorMessage\": null,\n  \"description\": \"Procesando pago de orden\",\n  \"createdAt\": \"2025-01-10T14:20:00\",\n  \"updatedAt\": \"2025-01-10T14:21:00\",\n  \"attemptCount\": 1,\n  \"correlationId\": \"abc-123-def\",\n  \"attempts\": []\n}"
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Payment not found"),
        @ApiResponse(responseCode = "400", description = "Invalid order ID")
    })
    public Mono<ResponseEntity<PaymentQueryResponse>> getPaymentByOrderId(
            @Parameter(description = "Order ID", example = "ord_1001") @PathVariable String orderId) {
        
        logger.info("Received request to get payment for order: {}", orderId);
        
        return paymentApplicationService.getPaymentByOrderId(orderId)
            .map(response -> ResponseEntity.ok(response))
            .onErrorResume(GetPaymentUseCase.PaymentNotFoundException.class, error -> {
                logger.warn("Payment not found for order: {}", error.getMessage());
                return Mono.just(ResponseEntity.notFound().build());
            })
            .onErrorResume(IllegalArgumentException.class, error -> {
                logger.warn("Invalid order ID: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            })
            .onErrorResume(Exception.class, error -> {
                logger.error("Failed to retrieve payment for order", error);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Checks the health of the payment service")
    @ApiResponse(
        responseCode = "200",
        description = "Service is healthy",
        content = @Content(
            mediaType = "text/plain",
            examples = @ExampleObject(value = "Payment Service is healthy")
        )
    )
    public Mono<ResponseEntity<String>> health() {
        return Mono.just(ResponseEntity.ok("Payment Service is healthy"));
    }
}