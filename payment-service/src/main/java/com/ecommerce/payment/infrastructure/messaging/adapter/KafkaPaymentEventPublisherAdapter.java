package com.ecommerce.payment.infrastructure.messaging.adapter;

import com.ecommerce.payment.domain.event.DomainEvent;
import com.ecommerce.payment.infrastructure.config.KafkaCorrelationConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Kafka Payment Event Publisher Adapter
 *
 * Publishes payment domain events to Kafka using a standard envelope
 * with correlation metadata for cross-service tracing.
 */
@Component
public class KafkaPaymentEventPublisherAdapter {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPaymentEventPublisherAdapter.class);

    private final ReactiveKafkaProducerTemplate<String, String> producerTemplate;
    private final ObjectMapper objectMapper;

    @Value("${KAFKA_TOPIC_PAYMENT_EVENTS:payment-events}")
    private String paymentEventsTopic;

    public KafkaPaymentEventPublisherAdapter(
            ReactiveKafkaProducerTemplate<String, String> producerTemplate,
            ObjectMapper objectMapper
    ) {
        this.producerTemplate = Objects.requireNonNull(producerTemplate, "ReactiveKafkaProducerTemplate cannot be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper cannot be null");
    }

    /**
     * Publish a single payment event to Kafka.
     */
    public Mono<Void> publish(DomainEvent event) {
        return serializeEvent(event)
            .flatMap(json -> sendRecord(event.getAggregateId(), json, event.getCorrelationId()))
            .doOnSuccess(unused -> logger.info("Published payment event {} for aggregate {}", event.getEventType(), event.getAggregateId()))
            .doOnError(error -> logger.error("Failed to publish payment event {}: {}", event.getEventType(), error.getMessage(), error));
    }

    /**
     * Publish multiple payment events to Kafka.
     */
    public Mono<Void> publishAll(List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return Mono.empty();
        }
        return Flux.fromIterable(events)
            .flatMap(this::publish)
            .then();
    }

    /**
     * Publish with retry for transient failures.
     */
    public Mono<Void> publishWithRetry(DomainEvent event, int maxRetries) {
        return publish(event)
            .retryWhen(Retry.backoff(maxRetries, Duration.ofMillis(200))
                .maxBackoff(Duration.ofSeconds(5))
                .jitter(0.3)
                .onRetryExhaustedThrow((spec, signal) -> signal.failure()))
            .doOnError(error -> logger.error("Retry exhausted for event {}: {}", event.getEventType(), error.getMessage(), error));
    }

    private Mono<Void> sendRecord(String key, String value, String correlationId) {
        ProducerRecord<String, String> record = new ProducerRecord<>(paymentEventsTopic, key, value);
        record = KafkaCorrelationConfig.withCorrelationId(record, correlationId);
        return producerTemplate.send(record)
            .then();
    }

    /**
     * Serialize domain event into envelope JSON.
     */
    private Mono<String> serializeEvent(DomainEvent event) {
        return Mono.fromCallable(() -> {
            try {
                EventEnvelope envelope = new EventEnvelope(
                    event.getEventId(),
                    event.getEventType(),
                    event.getAggregateId(),
                    "Payment",
                    event.getCorrelationId(),
                    null,
                    event.getOccurredOn(),
                    event.getVersion().intValue(),
                    objectMapper.writeValueAsString(event)
                );
                return objectMapper.writeValueAsString(envelope);
            } catch (JsonProcessingException e) {
                throw new EventSerializationException("Failed to serialize payment event: " + event.getEventType(), e);
            }
        });
    }

    /**
     * Envelope with metadata and payload for Kafka.
     */
    public static class EventEnvelope {
        private final String eventId;
        private final String eventType;
        private final String aggregateId;
        private final String aggregateType;
        private final String correlationId;
        private final String causationId;
        private final java.time.Instant occurredOn;
        private final int version;
        private final String payload;

        public EventEnvelope(String eventId, String eventType, String aggregateId, String aggregateType,
                              String correlationId, String causationId, java.time.Instant occurredOn,
                              int version, String payload) {
            this.eventId = eventId;
            this.eventType = eventType;
            this.aggregateId = aggregateId;
            this.aggregateType = aggregateType;
            this.correlationId = correlationId;
            this.causationId = causationId;
            this.occurredOn = occurredOn;
            this.version = version;
            this.payload = payload;
        }

        public String getEventId() { return eventId; }
        public String getEventType() { return eventType; }
        public String getAggregateId() { return aggregateId; }
        public String getAggregateType() { return aggregateType; }
        public String getCorrelationId() { return correlationId; }
        public String getCausationId() { return causationId; }
        public java.time.Instant getOccurredOn() { return occurredOn; }
        public int getVersion() { return version; }
        public String getPayload() { return payload; }
    }

    /**
     * Exception for event serialization failures.
     */
    public static class EventSerializationException extends RuntimeException {
        public EventSerializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}