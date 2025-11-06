package com.ecommerce.order.web.exception;

import com.ecommerce.order.application.handler.CancelOrderCommandHandler;
import com.ecommerce.order.web.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global Exception Handler
 * 
 * Handles exceptions across all controllers and provides consistent error responses.
 * Implements centralized error handling for the web layer.
 * 
 * Design Patterns Applied:
 * - Exception Handler Pattern: Centralized exception handling
 * - Template Method Pattern: Consistent error response structure
 * 
 * Web Layer:
 * - Handles all unhandled exceptions
 * - Provides consistent error response format
 * - Logs errors for monitoring and debugging
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handle validation errors
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleValidationErrors(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();
        
        logger.warn("Validation error on path: {} with correlation ID: {}", path, correlationId);
        
        List<ErrorResponse.ErrorDetail> details = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(this::mapFieldError)
            .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.validationError(path, correlationId, details);
        
        return Mono.just(ResponseEntity.badRequest().body(errorResponse));
    }

    /**
     * Handle input/binding errors (e.g., invalid UUID in path or body)
     */
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleServerWebInput(
            ServerWebInputException ex, ServerWebExchange exchange) {
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();

        logger.warn("Invalid request input on path: {} with correlation ID: {} - {}",
            path, correlationId, ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.badRequest(
            ex.getReason() != null ? ex.getReason() : "Invalid request input",
            path,
            correlationId
        );

        return Mono.just(ResponseEntity.badRequest().body(errorResponse));
    }

    /**
     * Handle order not found exceptions
     */
    @ExceptionHandler(CancelOrderCommandHandler.OrderNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleOrderNotFound(
            CancelOrderCommandHandler.OrderNotFoundException ex, ServerWebExchange exchange) {
        
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();
        
        logger.warn("Order not found on path: {} with correlation ID: {} - {}", 
            path, correlationId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.notFound(ex.getMessage(), path, correlationId);
        
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse));
    }
    
    /**
     * Handle illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleIllegalArgument(
            IllegalArgumentException ex, ServerWebExchange exchange) {
        
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();
        
        logger.warn("Illegal argument on path: {} with correlation ID: {} - {}", 
            path, correlationId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.badRequest(ex.getMessage(), path, correlationId);
        
        return Mono.just(ResponseEntity.badRequest().body(errorResponse));
    }
    
    /**
     * Handle illegal state exceptions
     */
    @ExceptionHandler(IllegalStateException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleIllegalState(
            IllegalStateException ex, ServerWebExchange exchange) {
        
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();
        
        logger.warn("Illegal state on path: {} with correlation ID: {} - {}", 
            path, correlationId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.badRequest(ex.getMessage(), path, correlationId);
        
        return Mono.just(ResponseEntity.badRequest().body(errorResponse));
    }
    
    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericException(
            Exception ex, ServerWebExchange exchange) {
        
        String correlationId = getCorrelationId(exchange);
        String path = exchange.getRequest().getPath().value();
        
        logger.error("Unexpected error on path: {} with correlation ID: {}", 
            path, correlationId, ex);
        
        ErrorResponse errorResponse = ErrorResponse.internalServerError(
            "An unexpected error occurred", path, correlationId);
        
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
    }
    
    /**
     * Map field error to error detail
     */
    private ErrorResponse.ErrorDetail mapFieldError(FieldError fieldError) {
        return new ErrorResponse.ErrorDetail(
            fieldError.getField(),
            fieldError.getRejectedValue(),
            fieldError.getDefaultMessage()
        );
    }
    
    /**
     * Extract correlation ID from request headers
     */
    private String getCorrelationId(ServerWebExchange exchange) {
        List<String> correlationIds = exchange.getRequest().getHeaders().get("X-Correlation-ID");
        return (correlationIds != null && !correlationIds.isEmpty()) 
            ? correlationIds.get(0) 
            : "unknown";
    }
}