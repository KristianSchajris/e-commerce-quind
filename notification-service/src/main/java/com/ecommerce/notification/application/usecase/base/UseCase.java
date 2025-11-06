package com.ecommerce.notification.application.usecase.base;

import reactor.core.publisher.Mono;

/**
 * Use Case Interface
 * 
 * Generic interface that defines the contract for all use cases in the application.
 * Provides a standardized execute method with type-safe request and response handling.
 * 
 * Application Layer:
 * - Use case contract definition
 * - Type-safe request/response handling
 * - Standardized execution pattern
 * 
 * @param <T> Request type
 * @param <R> Response type
 */
public interface UseCase<T, R> {
    
    /**
     * Execute the use case with the given request
     * 
     * @param request the request object containing input parameters
     * @return reactive response containing the result
     */
    Mono<R> execute(T request);
}