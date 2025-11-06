package com.ecommerce.order.infrastructure.logging;

import org.slf4j.MDC;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.Optional;
import java.util.UUID;

/**
 * Correlation ID Utilities
 * 
 * Utility class for working with correlation IDs in reactive contexts.
 * Provides methods to extract, set, and propagate correlation IDs.
 * 
 * Design Patterns Applied:
 * - Utility Pattern: Static utility methods for correlation ID operations
 * - Context Pattern: Manages correlation ID in reactive context
 * 
 * Observability:
 * - Consistent correlation ID handling
 * - Reactive context propagation
 * - MDC integration for logging
 */
public final class CorrelationIdUtils {
    
    private CorrelationIdUtils() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Get correlation ID from reactive context
     * 
     * @return Mono containing correlation ID if present
     */
    public static Mono<String> getCorrelationId() {
        return Mono.deferContextual(contextView -> {
            String correlationId = contextView.getOrDefault(
                CorrelationIdFilter.CORRELATION_ID_CONTEXT_KEY, 
                null
            );
            
            if (correlationId != null) {
                return Mono.just(correlationId);
            }
            
            // Fallback to MDC if not in reactive context
            String mdcCorrelationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
            if (mdcCorrelationId != null) {
                return Mono.just(mdcCorrelationId);
            }
            
            return Mono.empty();
        });
    }
    
    /**
     * Get correlation ID from reactive context or generate new one
     * 
     * @return Mono containing correlation ID
     */
    public static Mono<String> getOrGenerateCorrelationId() {
        return getCorrelationId()
            .switchIfEmpty(Mono.just(generateCorrelationId()));
    }
    
    /**
     * Execute operation with correlation ID in context
     * 
     * @param correlationId correlation ID to set
     * @param operation operation to execute
     * @param <T> operation result type
     * @return Mono with correlation ID in context
     */
    public static <T> Mono<T> withCorrelationId(String correlationId, Mono<T> operation) {
        return operation
            .contextWrite(Context.of(CorrelationIdFilter.CORRELATION_ID_CONTEXT_KEY, correlationId))
            .doOnEach(signal -> {
                if (signal.hasValue() || signal.hasError() || signal.isOnComplete()) {
                    MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, correlationId);
                }
            })
            .doFinally(signalType -> MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
    }
    
    /**
     * Execute operation with correlation ID from context
     * 
     * @param operation operation to execute
     * @param <T> operation result type
     * @return Mono with correlation ID propagated
     */
    public static <T> Mono<T> withCorrelationIdFromContext(Mono<T> operation) {
        return getCorrelationId()
            .flatMap(correlationId -> withCorrelationId(correlationId, operation))
            .switchIfEmpty(operation);
    }
    
    /**
     * Get correlation ID from current context (blocking)
     * 
     * @return correlation ID if present
     */
    public static Optional<String> getCurrentCorrelationId() {
        // Try MDC first (for blocking contexts)
        String mdcCorrelationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        if (mdcCorrelationId != null) {
            return Optional.of(mdcCorrelationId);
        }
        
        return Optional.empty();
    }
    
    /**
     * Set correlation ID in MDC (for blocking contexts)
     * 
     * @param correlationId correlation ID to set
     */
    public static void setCorrelationId(String correlationId) {
        if (correlationId != null) {
            MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, correlationId);
        }
    }
    
    /**
     * Clear correlation ID from MDC
     */
    public static void clearCorrelationId() {
        MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
    }
    
    /**
     * Generate a new correlation ID
     * 
     * @return new correlation ID
     */
    public static String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Validate correlation ID format
     * 
     * @param correlationId correlation ID to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidCorrelationId(String correlationId) {
        if (correlationId == null || correlationId.trim().isEmpty()) {
            return false;
        }
        
        // Basic validation - should be UUID format or at least reasonable length
        return correlationId.length() >= 8 && correlationId.length() <= 128;
    }
}