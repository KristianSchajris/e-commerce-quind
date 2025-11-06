package com.ecommerce.notification.infrastructure.logging;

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

@Component
@Order(-100)
@SuppressWarnings("null")
public class CorrelationIdFilter implements WebFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    @NonNull
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String CORRELATION_ID_CONTEXT_KEY = "correlationId";

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String correlationId = extractOrGenerateCorrelationId(exchange);

        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);

        return Objects.requireNonNull(
            chain.filter(exchange)
                .contextWrite(Context.of(CORRELATION_ID_CONTEXT_KEY, correlationId))
                .doOnEach(signal -> {
                    if (signal.hasValue() || signal.hasError() || signal.isOnComplete()) {
                        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
                    }
                })
                .doFinally(signalType -> MDC.remove(CORRELATION_ID_MDC_KEY))
        );
    }

    @NonNull
    private String extractOrGenerateCorrelationId(@NonNull ServerWebExchange exchange) {
        String correlationId = exchange.getRequest()
            .getHeaders()
            .getFirst(CORRELATION_ID_HEADER);

        if (correlationId == null || correlationId.trim().isEmpty()) {
            return generateCorrelationId();
        }

        return Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
    }

    @NonNull
    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}