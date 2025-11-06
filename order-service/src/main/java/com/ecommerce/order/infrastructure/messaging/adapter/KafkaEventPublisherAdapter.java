package com.ecommerce.order.infrastructure.messaging.adapter;

import com.ecommerce.order.domain.event.DomainEvent;
import com.ecommerce.order.domain.port.EventPublisher;
import com.ecommerce.order.infrastructure.config.KafkaCorrelationConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Kafka Event Publisher Adapter
 * 
 * Implements the EventPublisher port using Apache Kafka for event publishing.
 * Provides reactive event publishing with retry mechanisms.
 * 
 * Design Patterns Applied:
 * - Adapter Pattern: Adapts Kafka producer to domain port
 * - Publisher Pattern: Publishes events to interested subscribers
 * - Reactive Pattern: Non-blocking event publishing
 * 
 * Infrastructure Layer:
 * - Implements domain port (EventPublisher)
 * - Uses Kafka for event publishing
 * - Handles serialization and error recovery
 */
@Component
@SuppressWarnings("null") // Suppress null warnings as values are validated and error handling is implemented
public class KafkaEventPublisherAdapter implements EventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaEventPublisherAdapter.class);
    
    private static final String DEFAULT_TOPIC = "order-events";
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final Duration RETRY_DELAY = Duration.ofSeconds(1);
    
    private final ReactiveKafkaProducerTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    /**
     * Constructor with dependency injection
     * 
     * @param kafkaTemplate reactive Kafka producer template
     * @param objectMapper JSON object mapper
     */
    public KafkaEventPublisherAdapter(
            ReactiveKafkaProducerTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "Kafka template cannot be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "Object mapper cannot be null");
    }
    
    @Override
    public Mono<Void> publish(DomainEvent event) {
        logger.debug("Publishing domain event: {} for aggregate: {}", 
            event.getEventType(), event.getAggregateId());
        
        return serializeEvent(event)
            .flatMap(eventJson -> publishToKafkaWithRetryAndCorrelation(DEFAULT_TOPIC, event.getAggregateId(), eventJson, DEFAULT_MAX_RETRIES))
            .doOnSuccess(unused -> logger.info("Successfully published event: {} for aggregate: {}", 
                event.getEventType(), event.getAggregateId()))
            .doOnError(error -> logger.error("Failed to publish event: {} for aggregate: {}", 
                event.getEventType(), event.getAggregateId(), error));
    }
    
    @Override
    public Mono<Void> publishAll(List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            logger.debug("No events to publish");
            return Mono.empty();
        }
        
        logger.debug("Publishing {} domain events", events.size());
        
        return Flux.fromIterable(events)
            .flatMap(this::publish)
            .then()
            .doOnSuccess(unused -> logger.info("Successfully published {} events", events.size()))
            .doOnError(error -> logger.error("Failed to publish {} events", events.size(), error));
    }
    
    @Override
    public Mono<Void> publishWithRetry(DomainEvent event, int maxRetries) {
        logger.debug("Publishing domain event with retry: {} for aggregate: {} (max retries: {})", 
            event.getEventType(), event.getAggregateId(), maxRetries);
        
        return serializeEvent(event)
            .flatMap(eventJson -> publishToKafkaWithRetryAndCorrelation(DEFAULT_TOPIC, event.getAggregateId(), eventJson, maxRetries))
            .doOnSuccess(unused -> logger.info("Successfully published event with retry: {} for aggregate: {}", 
                event.getEventType(), event.getAggregateId()))
            .doOnError(error -> logger.error("Failed to publish event with retry: {} for aggregate: {} after {} retries", 
                event.getEventType(), event.getAggregateId(), maxRetries, error));
    }
    
    @Override
    public Mono<Void> publishToTopic(DomainEvent event, String topic) {
        logger.debug("Publishing domain event to topic {}: {} for aggregate: {}", 
            topic, event.getEventType(), event.getAggregateId());
        
        return serializeEvent(event)
            .flatMap(eventJson -> publishToKafkaWithRetryAndCorrelation(topic, event.getAggregateId(), eventJson, DEFAULT_MAX_RETRIES))
            .doOnSuccess(unused -> logger.info("Successfully published event to topic {}: {} for aggregate: {}", 
                topic, event.getEventType(), event.getAggregateId()))
            .doOnError(error -> logger.error("Failed to publish event to topic {}: {} for aggregate: {}", 
                topic, event.getEventType(), event.getAggregateId(), error));
    }
    
    @Override
    public Mono<Boolean> isHealthy() {
        logger.debug("Checking Kafka event publisher health");
        
        // Simple health check - try to get metadata
        return Mono.fromCallable(() -> {
                // In a real implementation, you might check Kafka cluster health
                // For now, we'll assume it's healthy if the template is available
                return kafkaTemplate != null;
            })
            .doOnNext(healthy -> logger.debug("Kafka event publisher health: {}", healthy))
            .doOnError(error -> logger.error("Failed to check Kafka event publisher health", error))
            .onErrorReturn(false);
    }
    
    /**
     * Serialize domain event to JSON
     * 
     * @param event domain event
     * @return JSON representation
     */
    private Mono<String> serializeEvent(DomainEvent event) {
        return Mono.fromCallable(() -> {
            try {
                EventEnvelope envelope = new EventEnvelope(
                    event.getEventId(),
                    event.getEventType(),
                    event.getAggregateId(),
                    "Order", // hardcoded since getAggregateType() doesn't exist
                    event.getCorrelationId(),
                    null, // getCausationId() doesn't exist in DomainEvent
                    event.getOccurredOn(),
                    event.getVersion().intValue(),
                    objectMapper.writeValueAsString(event)
                );
                return objectMapper.writeValueAsString(envelope);
            } catch (JsonProcessingException e) {
                throw new EventSerializationException("Failed to serialize event: " + event.getEventType(), e);
            }
        });
    }
    

    
    /**
     * Publish event to Kafka topic with retry and correlation ID
     * 
     * @param topic Kafka topic
     * @param key message key
     * @param eventJson serialized event
     * @param maxRetries maximum number of retries
     * @return completion signal
     */
    private Mono<Void> publishToKafkaWithRetryAndCorrelation(String topic, String key, String eventJson, int maxRetries) {
        return KafkaCorrelationConfig.createRecordWithCorrelationId(topic, key, eventJson)
            .flatMap(record -> {
                ProducerRecord<String, String> safeRecord = Objects.requireNonNull(record, "Producer record cannot be null");
                String correlationId = extractCorrelationIdFromRecord(safeRecord);
                KafkaCorrelationConfig.logKafkaOperation("produce", topic, correlationId, "event=" + key + ", retries=" + maxRetries);
                
                return kafkaTemplate.send(safeRecord)
                    .retryWhen(Retry.backoff(maxRetries, RETRY_DELAY)
                        .doBeforeRetry(retrySignal -> logger.warn("Retrying event publication to topic {} (attempt: {}) [correlationId={}]", 
                            topic, retrySignal.totalRetries() + 1, correlationId)))
                    .doOnNext(result -> logger.debug("Event published to topic {} with offset: {} after retries [correlationId={}]", 
                        topic, result.recordMetadata().offset(), correlationId));
            })
            .then();
    }
    
    /**
     * Extract correlation ID from producer record headers
     * 
     * @param record producer record
     * @return correlation ID or "unknown"
     */
    private String extractCorrelationIdFromRecord(ProducerRecord<String, String> record) {
        return KafkaCorrelationConfig.extractCorrelationId(record)
            .orElse("unknown");
    }
    
    /**
     * Event Envelope for Kafka messages
     * Contains metadata and payload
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
        
        // Getters for JSON serialization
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
     * Exception for event serialization failures
     */
    public static class EventSerializationException extends RuntimeException {
        public EventSerializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}