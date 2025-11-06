package com.ecommerce.order.infrastructure.logging;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.Objects;
import java.util.UUID;

/**
 * Correlation ID Filter
 * 
 * WebFlux filter that extracts or generates correlation IDs for request tracing.
 * Ensures all requests have a correlation ID for distributed tracing.
 * 
 * Design Patterns Applied:
 * - Chain of Responsibility Pattern: Part of WebFlux filter chain
 * - Decorator Pattern: Decorates requests with correlation ID
 * 
 * Observability:
 * - Distributed tracing across microservices
 * - Request correlation for debugging
 * - Audit trail consistency
 */
@Component
@Order(-100) // Execute early in the filter chain
@SuppressWarnings("null") // Suppress null warnings as correlation ID is guaranteed to be non-null
public class CorrelationIdFilter implements WebFilter {
    
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    @NonNull
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String CORRELATION_ID_CONTEXT_KEY = "correlationId";
    
    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        // Extract or generate correlation ID
        String correlationId = extractOrGenerateCorrelationId(exchange);
        
        // Add correlation ID to response headers
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);
        
        // Continue with the filter chain, propagating correlation ID in reactive context
        return Objects.requireNonNull(
            chain.filter(exchange)
                .contextWrite(Context.of(CORRELATION_ID_CONTEXT_KEY, correlationId))
                .doOnEach(signal -> {
                    // Set MDC for each signal in the reactive stream
                    if (signal.hasValue() || signal.hasError() || signal.isOnComplete()) {
                        // Always use the original correlation ID to avoid null safety issues
                        // correlationId is guaranteed to be non-null by generateCorrelationId()
                        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
                    }
                })
                .doFinally(signalType -> {
                    // Clean up MDC when request completes
                    MDC.remove(CORRELATION_ID_MDC_KEY);
                })
        );
    }
    
    /**
     * Extract correlation ID from request headers or generate a new one
     * 
     * @param exchange the server web exchange
     * @return correlation ID
     */
    @NonNull
    private String extractOrGenerateCorrelationId(@NonNull ServerWebExchange exchange) {
        String correlationId = exchange.getRequest()
            .getHeaders()
            .getFirst(CORRELATION_ID_HEADER);
            
        if (correlationId == null || correlationId.trim().isEmpty()) {
            return generateCorrelationId();
        }
        
        // Ensure we never return null using Objects.requireNonNull
        return Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
    }
    
    /**
     * Generate a new correlation ID
     * 
     * @return new correlation ID
     */
    @NonNull
    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}