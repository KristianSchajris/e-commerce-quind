package com.ecommerce.notification.infrastructure.config;

import com.ecommerce.notification.infrastructure.logging.CorrelationIdFilter;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Configuration
public class KafkaCorrelationConfig {

    private static final String CORRELATION_ID_KAFKA_HEADER = "correlationId";

    public static <K, V> ProducerRecord<K, V> withCorrelationId(ProducerRecord<K, V> record, String correlationId) {
        if (correlationId != null) {
            record.headers().add(CORRELATION_ID_KAFKA_HEADER, correlationId.getBytes(StandardCharsets.UTF_8));
        }
        return record;
    }

    public static Optional<String> extractCorrelationId(ConsumerRecord<?, ?> record) {
        Headers headers = record.headers();
        Header correlationHeader = headers.lastHeader(CORRELATION_ID_KAFKA_HEADER);
        if (correlationHeader != null && correlationHeader.value() != null) {
            return Optional.of(new String(correlationHeader.value(), StandardCharsets.UTF_8));
        }
        return Optional.empty();
    }

    public static <K, V, T> Mono<T> processWithCorrelationId(
            ConsumerRecord<K, V> record,
            java.util.function.Function<ConsumerRecord<K, V>, Mono<T>> processor) {

        Optional<String> correlationId = extractCorrelationId(record);

        if (correlationId.isPresent()) {
            return processor.apply(record)
                .contextWrite(Context.of(CorrelationIdFilter.CORRELATION_ID_CONTEXT_KEY, correlationId.get()))
                .doOnEach(signal -> {
                    if (signal.hasValue() || signal.hasError() || signal.isOnComplete()) {
                        MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, correlationId.get());
                    }
                })
                .doFinally(signalType -> MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
        } else {
            return processor.apply(record);
        }
    }
}