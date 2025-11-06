package com.ecommerce.order.web.controller;

import com.ecommerce.order.application.command.CancelOrderCommand;
import com.ecommerce.order.application.query.GetOrderQuery;
import com.ecommerce.order.application.query.GetOrdersByCustomerQuery;
import com.ecommerce.order.application.usecase.CancelOrderUseCase;
import com.ecommerce.order.application.usecase.CreateOrderUseCase;
import com.ecommerce.order.application.usecase.GetOrderUseCase;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.OrderId;
import com.ecommerce.order.web.dto.CancelOrderRequest;
import com.ecommerce.order.web.dto.CreateOrderRequest;
import com.ecommerce.order.web.dto.OrderResponse;
import com.ecommerce.order.web.mapper.OrderDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Objects;
import java.util.UUID;

/**
 * Order Controller
 * 
 * REST controller for order management operations.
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
 */
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order management operations")
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    private final CreateOrderUseCase createOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final OrderDtoMapper orderDtoMapper;
    
    /**
     * Constructor with dependency injection
     */
    public OrderController(
            CreateOrderUseCase createOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase,
            GetOrderUseCase getOrderUseCase,
            OrderDtoMapper orderDtoMapper) {
        this.createOrderUseCase = Objects.requireNonNull(createOrderUseCase, "Create order use case cannot be null");
        this.cancelOrderUseCase = Objects.requireNonNull(cancelOrderUseCase, "Cancel order use case cannot be null");
        this.getOrderUseCase = Objects.requireNonNull(getOrderUseCase, "Get order use case cannot be null");
        this.orderDtoMapper = Objects.requireNonNull(orderDtoMapper, "Order DTO mapper cannot be null");
    }
    
    /**
     * Create a new order
     */
    @PostMapping
    @Operation(
        summary = "Create a new order",
        description = "Creates a new order with the provided details",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                schema = @Schema(implementation = CreateOrderRequest.class),
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                    name = "CreateOrderExample",
                    value = "{\n  \"customerId\": 123,\n  \"items\": [\n    {\n      \"productId\": 1001,\n      \"productName\": \"Wireless Mouse\",\n      \"quantity\": 2,\n      \"unitPrice\": 19.99,\n      \"currency\": \"EUR\"\n    }\n  ],\n  \"shippingAddress\": {\n    \"street\": \"Main St 123\",\n    \"city\": \"Madrid\",\n    \"state\": \"MD\",\n    \"postalCode\": \"09085\",\n    \"country\": \"ES\"\n  },\n  \"paymentMethod\": \"CREDIT_CARD\"\n}"
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Order created successfully",
                    content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        String finalCorrelationId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        logger.info("Creating order for customer: {} with correlation ID: {}", 
            request.getCustomerId(), finalCorrelationId);
        
        return Mono.fromCallable(() -> orderDtoMapper.toCommand(request, finalCorrelationId))
            .flatMap(createOrderUseCase::execute)
            .flatMap(orderId -> getOrderUseCase.execute(GetOrderQuery.of(orderId, finalCorrelationId)))
            .map(orderDtoMapper::toResponse)
            .map(orderResponse -> {
                URI location = Objects.requireNonNull(
                    URI.create("/api/v1/orders/" + orderResponse.getOrderId()),
                    "URI cannot be null"
                );
                return ResponseEntity
                    .created(location)
                    .header("X-Correlation-ID", finalCorrelationId)
                    .body(orderResponse);
            })
            .doOnSuccess(response -> {
                OrderResponse responseBody = response.getBody();
                if (responseBody != null) {
                    logger.info("Successfully created order: {} with correlation ID: {}", 
                        responseBody.getOrderId(), finalCorrelationId);
                }
            })
            .doOnError(error -> logger.error("Failed to create order for customer: {} with correlation ID: {}", 
                request.getCustomerId(), finalCorrelationId, error));
    }
    
    /**
     * Get order by ID
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID", description = "Retrieves an order by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order found",
            content = @Content(
                schema = @Schema(implementation = OrderResponse.class),
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                    name = "OrderResponseExample",
                    value = "{\n  \"orderId\": 9876,\n  \"customerId\": 123,\n  \"status\": \"CREATED\",\n  \"items\": [\n    {\n      \"productId\": 1001,\n      \"productName\": \"Wireless Mouse\",\n      \"quantity\": 2,\n      \"unitPrice\": 19.99,\n      \"totalPrice\": 39.98,\n      \"currency\": \"EUR\"\n    }\n  ],\n  \"totalAmount\": 39.98,\n  \"currency\": \"EUR\",\n  \"shippingAddress\": {\n    \"street\": \"Main St 123\",\n    \"city\": \"Madrid\",\n    \"state\": \"MD\",\n    \"postalCode\": \"09085\",\n    \"country\": \"ES\"\n  },\n  \"createdAt\": \"2025-01-01T10:00:00Z\",\n  \"lastModifiedAt\": \"2025-01-01T10:05:00Z\",\n  \"version\": 1\n}"
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<OrderResponse>> getOrder(
            @Parameter(description = "Order ID", example = "9876") @PathVariable Long orderId,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        String finalCorrelationId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        logger.debug("Getting order: {} with correlation ID: {}", orderId, finalCorrelationId);
        
        GetOrderQuery query = GetOrderQuery.of(OrderId.of(orderId), finalCorrelationId);
        
        return getOrderUseCase.execute(query)
            .map(orderDtoMapper::toResponse)
            .map(orderResponse -> ResponseEntity.ok()
                .header("X-Correlation-ID", finalCorrelationId)
                .body(orderResponse))
            .switchIfEmpty(Mono.just(ResponseEntity.notFound()
                .header("X-Correlation-ID", finalCorrelationId)
                .build()))
            .doOnNext(response -> {
                if (response.getStatusCode() == HttpStatus.OK) {
                    logger.debug("Successfully retrieved order: {} with correlation ID: {}", orderId, finalCorrelationId);
                } else {
                    logger.debug("Order not found: {} with correlation ID: {}", orderId, finalCorrelationId);
                }
            })
            .doOnError(error -> logger.error("Failed to get order: {} with correlation ID: {}", 
                orderId, finalCorrelationId, error));
    }
    
    /**
     * Get orders by customer ID
     */
    @GetMapping
    @Operation(summary = "Get orders by customer", description = "Retrieves orders for a specific customer with pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
            content = @Content(
                array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                    schema = @Schema(implementation = OrderResponse.class)
                ),
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                    name = "OrdersListExample",
                    value = "[{\n  \"orderId\": 9876,\n  \"customerId\": 123,\n  \"status\": \"CREATED\",\n  \"items\": [{\n    \"productId\": 1001,\n    \"productName\": \"Wireless Mouse\",\n    \"quantity\": 2,\n    \"unitPrice\": 19.99,\n    \"totalPrice\": 39.98,\n    \"currency\": \"EUR\"\n  }],\n  \"totalAmount\": 39.98,\n  \"currency\": \"EUR\",\n  \"shippingAddress\": {\n    \"street\": \"Main St 123\",\n    \"city\": \"Madrid\",\n    \"state\": \"MD\",\n    \"postalCode\": \"09085\",\n    \"country\": \"ES\"\n  },\n  \"createdAt\": \"2025-01-01T10:00:00Z\",\n  \"lastModifiedAt\": \"2025-01-01T10:05:00Z\",\n  \"version\": 1\n}]"
                )
            )
        ),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Flux<OrderResponse> getOrdersByCustomer(
        @Parameter(description = "Customer ID", example = "123") @RequestParam Long customerId,
        @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") @Min(0) Integer page,
        @Parameter(description = "Page size", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer size,
        @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
        @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId
    ) {
        
        String finalCorrelationId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        logger.debug("Getting orders for customer: {} (page: {}, size: {}) with correlation ID: {}", 
            customerId, page, size, finalCorrelationId);
        
        GetOrdersByCustomerQuery query = GetOrdersByCustomerQuery.of(
            CustomerId.of(customerId), page, size, finalCorrelationId);
        
        // TODO: Implement query handler for GetOrdersByCustomerQuery
        // For now, we'll log the query and return an empty flux as a placeholder
        logger.debug("Executing query: {} with correlation ID: {}", query.getClass().getSimpleName(), finalCorrelationId);
        
        return Flux.<OrderResponse>empty()
            .doOnComplete(() -> logger.debug("Successfully retrieved orders for customer: {} with correlation ID: {}", 
                customerId, finalCorrelationId))
            .doOnError(error -> logger.error("Failed to get orders for customer: {} with correlation ID: {}", 
                customerId, finalCorrelationId, error));
    }
    
    /**
     * Cancel an order
     */
    @PatchMapping("/{orderId}/cancel")
    @Operation(
        summary = "Cancel an order",
        description = "Cancels an existing order",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                schema = @Schema(implementation = CancelOrderRequest.class),
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                    name = "CancelOrderExample",
                    value = "{\n  \"reason\": \"Customer requested cancellation before shipment\"\n}"
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or order cannot be cancelled"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<Void>> cancelOrder(
            @Parameter(description = "Order ID", example = "9876") @PathVariable Long orderId,
            @Valid @RequestBody CancelOrderRequest request,
            @Parameter(name = "X-Correlation-ID", description = "Correlation ID for tracing", example = "abc-123-def")
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        String finalCorrelationId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        logger.info("Cancelling order: {} with reason: {} and correlation ID: {}", 
            orderId, request.getReason(), finalCorrelationId);
        
        CancelOrderCommand command = CancelOrderCommand.byCustomer(
            OrderId.of(orderId), 
            request.getReason(), 
            finalCorrelationId
        );
        
        return cancelOrderUseCase.execute(command)
            .then(Mono.just(ResponseEntity.ok()
                .header("X-Correlation-ID", finalCorrelationId)
                .<Void>build()))
            .doOnSuccess(response -> logger.info("Successfully cancelled order: {} with correlation ID: {}", 
                orderId, finalCorrelationId))
            .doOnError(error -> logger.error("Failed to cancel order: {} with correlation ID: {}", 
                orderId, finalCorrelationId, error));
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Checks the health of the order service")
    @ApiResponse(responseCode = "200", description = "Service is healthy",
        content = @Content(
            mediaType = "text/plain",
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                value = "Order Service is healthy"
            )
        )
    )
    public Mono<ResponseEntity<String>> health() {
        return Mono.just(ResponseEntity.ok("Order Service is healthy"));
    }
}