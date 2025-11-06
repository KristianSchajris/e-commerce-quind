package com.ecommerce.notification.infrastructure.logging;

import org.slf4j.MDC;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.Optional;
import java.util.UUID;

public final class CorrelationIdUtils {

    private CorrelationIdUtils() {}

    public static Mono<String> getCorrelationId() {
        return Mono.deferContextual(contextView -> {
            String correlationId = contextView.getOrDefault(
                CorrelationIdFilter.CORRELATION_ID_CONTEXT_KEY,
                null
            );

            if (correlationId != null) {
                return Mono.just(correlationId);
            }

            String mdcCorrelationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
            if (mdcCorrelationId != null) {
                return Mono.just(mdcCorrelationId);
            }

            return Mono.empty();
        });
    }

    public static Mono<String> getOrGenerateCorrelationId() {
        return getCorrelationId().switchIfEmpty(Mono.just(generateCorrelationId()));
    }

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

    public static <T> Mono<T> withCorrelationIdFromContext(Mono<T> operation) {
        return getCorrelationId()
            .flatMap(correlationId -> withCorrelationId(correlationId, operation))
            .switchIfEmpty(operation);
    }

    public static Optional<String> getCurrentCorrelationId() {
        String mdcCorrelationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        if (mdcCorrelationId != null) {
            return Optional.of(mdcCorrelationId);
        }
        return Optional.empty();
    }

    public static void setCorrelationId(String correlationId) {
        if (correlationId != null) {
            MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, correlationId);
        }
    }

    public static void clearCorrelationId() {
        MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
    }

    public static String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}