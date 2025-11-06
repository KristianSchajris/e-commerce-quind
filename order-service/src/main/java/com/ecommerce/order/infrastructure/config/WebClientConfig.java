package com.ecommerce.order.infrastructure.config;

import com.ecommerce.order.infrastructure.logging.CorrelationIdFilter;
import com.ecommerce.order.infrastructure.logging.CorrelationIdUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient Configuration
 * 
 * Configures WebClient with correlation ID propagation for outbound HTTP calls.
 * Ensures correlation IDs are propagated across service boundaries.
 * 
 * Design Patterns Applied:
 * - Decorator Pattern: Decorates WebClient with correlation ID filter
 * - Chain of Responsibility Pattern: Part of WebClient filter chain
 * 
 * Observability:
 * - Distributed tracing across service calls
 * - Request correlation for debugging
 * - End-to-end observability
 */
@Configuration
public class WebClientConfig {
    
    /**
     * Create WebClient with correlation ID propagation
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
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId)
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