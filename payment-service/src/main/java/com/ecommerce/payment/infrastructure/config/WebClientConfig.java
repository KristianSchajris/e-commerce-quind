package com.ecommerce.payment.infrastructure.config;

import com.ecommerce.payment.infrastructure.logging.CorrelationIdFilter;
import com.ecommerce.payment.infrastructure.logging.CorrelationIdUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient Configuration for Payment Service
 * 
 * Configures WebClient for external payment gateway communication.
 * Includes correlation ID propagation and request logging for observability.
 * 
 * Design Patterns Applied:
 * - Decorator Pattern: Decorates WebClient with filters
 * - Chain of Responsibility Pattern: Part of WebClient filter chain
 * 
 * Infrastructure Layer:
 * - Provides HTTP client infrastructure for external service communication
 * - Ensures correlation ID propagation across service boundaries
 * - Implements request/response logging for debugging
 */
@Configuration
public class WebClientConfig {
    
    private static final String CORRELATION_ID_HEADER = CorrelationIdFilter.CORRELATION_ID_HEADER;
    
    /**
     * Create WebClient for external payment gateway communication
     * 
     * Configured with:
     * - Correlation ID propagation filter
     * - Request logging filter
     * - Error handling capabilities
     * 
     * @return configured WebClient
     */
    @Bean
    @NonNull
    public WebClient webClient() {
        ExchangeFilterFunction correlationFilter = correlationIdPropagationFilter();
        ExchangeFilterFunction logFilter = loggingFilter();
        
        return WebClient.builder()
            .filter(correlationFilter)
            .filter(logFilter)
            .build();
    }
    
    /**
     * Filter to propagate correlation ID in outbound requests
     * 
     * @return correlation ID propagation filter
     */
    @NonNull
    private ExchangeFilterFunction correlationIdPropagationFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            if (clientRequest == null) {
                return Mono.empty();
            }
            
            return CorrelationIdUtils.getCorrelationId()
                .map(correlationId -> {
                    ClientRequest modifiedRequest = ClientRequest.from(clientRequest)
                        .header(CORRELATION_ID_HEADER, correlationId)
                        .build();
                    return modifiedRequest;
                })
                .switchIfEmpty(Mono.just(clientRequest));
        });
    }
    
    /**
     * Filter to log outbound requests with correlation ID
     * 
     * @return logging filter
     */
    @NonNull
    private ExchangeFilterFunction loggingFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            if (clientRequest == null) {
                return Mono.empty();
            }
            
            return CorrelationIdUtils.getCorrelationId()
                .doOnNext(correlationId -> {
                    // Log outbound request with correlation ID
                    org.slf4j.LoggerFactory.getLogger(WebClientConfig.class)
                        .info("Outbound HTTP request: {} {} [correlationId={}]", 
                            clientRequest.method(), 
                            clientRequest.url(), 
                            correlationId);
                })
                .then(Mono.just(clientRequest));
        });
    }
}