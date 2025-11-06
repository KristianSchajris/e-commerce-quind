package com.ecommerce.notification.infrastructure.logging;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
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
@SuppressWarnings("null")
public class CorrelationIdWebFilter implements WebFilter, Ordered {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String TRACE_ID_HEADER = "X-Trace-ID";
    private static final String USER_ID_HEADER = "X-User-ID";

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        final String finalCorrelationId = Objects.requireNonNull(correlationId, "Correlation ID cannot be null");

        String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
        String userId = exchange.getRequest().getHeaders().getFirst(USER_ID_HEADER);

        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, finalCorrelationId);

        MDC.put(LoggingConstants.CORRELATION_ID, finalCorrelationId);
        if (traceId != null) {
            MDC.put(LoggingConstants.TRACE_ID, traceId);
        }
        if (userId != null) {
            MDC.put(LoggingConstants.USER_ID, userId);
        }

        Context context = Context.of(
            LoggingConstants.CORRELATION_ID, finalCorrelationId,
            LoggingConstants.TRACE_ID, traceId != null ? traceId : "",
            LoggingConstants.USER_ID, userId != null ? userId : ""
        );

        return Objects.requireNonNull(
            chain.filter(exchange)
                .contextWrite(context)
                .doFinally(signalType -> MDC.clear())
        );
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}