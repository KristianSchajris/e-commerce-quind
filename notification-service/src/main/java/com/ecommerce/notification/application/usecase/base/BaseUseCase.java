package com.ecommerce.notification.application.usecase.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

/**
 * Base Use Case Abstract Class
 * 
 * Provides common functionality for all use cases including:
 * - Standardized logging and error handling
 * - Request validation framework
 * - Correlation ID generation
 * - Execution time tracking
 * - Exception handling patterns
 * 
 * Application Layer:
 * - Common use case functionality
 * - Standardized execution patterns
 * - Cross-cutting concerns handling
 * 
 * @param <T> Request type
 * @param <R> Response type
 */
public abstract class BaseUseCase<T, R> implements UseCase<T, R> {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    @Override
    public final Mono<R> execute(T request) {
        String correlationId = generateCorrelationId();
        Instant startTime = Instant.now();
        
        logger.info("Executing use case: {} with correlation ID: {}", 
            getUseCaseName(), correlationId);
        
        return Mono.fromCallable(() -> {
                // Create execution context
                UseCaseExecutionContext context = new UseCaseExecutionContext(
                    correlationId, 
                    getUserId(request), 
                    startTime
                );
                
                // Validate request
                validateRequest(request);
                
                return context;
            })
            .flatMap(context -> doExecute(request, context))
            .doOnSuccess(response -> logSuccess(request, response, correlationId, startTime))
            .doOnError(error -> logError(request, error, correlationId, startTime))
            .onErrorResume(throwable -> handleError(throwable, request, correlationId));
    }
    
    /**
     * Validate the request before execution
     * 
     * @param request the request to validate
     * @throws UseCaseValidationException if validation fails
     */
    protected void validateRequest(T request) {
        if (request == null) {
            throw new UseCaseValidationException("Request cannot be null");
        }
        
        // Delegate to specific validation
        doValidateRequest(request);
    }
    
    /**
     * Generate correlation ID for tracing
     * 
     * @return unique correlation ID
     */
    protected String generateCorrelationId() {
        return getUseCasePrefix() + "_" + 
               UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Handle errors that occur during use case execution
     * 
     * @param throwable the error that occurred
     * @param request the original request
     * @param correlationId correlation ID for tracing
     * @return error response
     */
    protected Mono<R> handleError(Throwable throwable, T request, String correlationId) {
        if (throwable instanceof UseCaseValidationException) {
            return Mono.error(throwable);
        }
        
        if (throwable instanceof UseCaseBusinessException) {
            return Mono.error(throwable);
        }
        
        // Wrap unexpected errors
        UseCaseExecutionException executionException = new UseCaseExecutionException(
            "Unexpected error in use case: " + getUseCaseName(),
            throwable,
            getUseCaseName(),
            correlationId
        );
        
        return Mono.error(executionException);
    }
    
    /**
     * Log successful execution
     * 
     * @param request original request
     * @param response execution response
     * @param correlationId correlation ID
     * @param startTime execution start time
     */
    protected void logSuccess(T request, R response, String correlationId, Instant startTime) {
        long executionTime = Instant.now().toEpochMilli() - startTime.toEpochMilli();
        logger.info("Use case: {} completed successfully with correlation ID: {} in {}ms", 
            getUseCaseName(), correlationId, executionTime);
        
        // Log additional success details if needed
        logSuccessDetails(request, response, correlationId);
    }
    
    /**
     * Log error during execution
     * 
     * @param request original request
     * @param error error that occurred
     * @param correlationId correlation ID
     * @param startTime execution start time
     */
    protected void logError(T request, Throwable error, String correlationId, Instant startTime) {
        long executionTime = Instant.now().toEpochMilli() - startTime.toEpochMilli();
        logger.error("Use case: {} failed with correlation ID: {} after {}ms", 
            getUseCaseName(), correlationId, executionTime, error);
        
        // Log additional error details if needed
        logErrorDetails(request, error, correlationId);
    }
    
    /**
     * Get user ID from request for auditing
     * 
     * @param request the request
     * @return user ID or null if not available
     */
    protected String getUserId(T request) {
        // Default implementation returns null
        // Override in specific use cases if user context is available
        return null;
    }
    
    /**
     * Get use case name for logging
     * 
     * @return use case name
     */
    protected String getUseCaseName() {
        return getClass().getSimpleName();
    }
    
    /**
     * Get use case prefix for correlation ID generation
     * 
     * @return use case prefix
     */
    protected String getUseCasePrefix() {
        String className = getClass().getSimpleName();
        // Convert CamelCase to UPPER_CASE
        return className.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }
    
    /**
     * Log additional success details (override if needed)
     * 
     * @param request original request
     * @param response execution response
     * @param correlationId correlation ID
     */
    protected void logSuccessDetails(T request, R response, String correlationId) {
        // Default implementation does nothing
        // Override in specific use cases for additional logging
    }
    
    /**
     * Log additional error details (override if needed)
     * 
     * @param request original request
     * @param error error that occurred
     * @param correlationId correlation ID
     */
    protected void logErrorDetails(T request, Throwable error, String correlationId) {
        // Default implementation does nothing
        // Override in specific use cases for additional logging
    }
    
    /**
     * Perform request-specific validation
     * 
     * @param request the request to validate
     * @throws UseCaseValidationException if validation fails
     */
    protected abstract void doValidateRequest(T request);
    
    /**
     * Execute the specific use case logic
     * 
     * @param request the request
     * @param context execution context
     * @return response
     */
    protected abstract Mono<R> doExecute(T request, UseCaseExecutionContext context);
}