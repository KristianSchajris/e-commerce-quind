package com.ecommerce.order.infrastructure.config;

import com.ecommerce.order.infrastructure.logging.CorrelationIdFilter;
import com.ecommerce.order.infrastructure.logging.CorrelationIdUtils;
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

/**
 * Kafka Correlation Configuration
 * 
 * Configures Kafka producers and consumers with correlation ID propagation.
 * Ensures correlation IDs are propagated through event-driven communication.
 * 
 * Design Patterns Applied:
 * - Decorator Pattern: Decorates Kafka templates with correlation ID handling
 * - Observer Pattern: Observes and logs Kafka message correlation
 * 
 * Observability:
 * - Event correlation across services
 * - Distributed tracing through message queues
 * - End-to-end request tracking
 */
@Configuration
public class KafkaCorrelationConfig {
    
    private static final String CORRELATION_ID_KAFKA_HEADER = "correlationId";
    
    /**
     * Enhance producer record with correlation ID
     * 
     * @param record original producer record
     * @param correlationId correlation ID to add
     * @param <K> key type
     * @param <V> value type
     * @return enhanced producer record
     */
    public static <K, V> ProducerRecord<K, V> withCorrelationId(ProducerRecord<K, V> record, String correlationId) {
        if (correlationId != null) {
            record.headers().add(CORRELATION_ID_KAFKA_HEADER, correlationId.getBytes(StandardCharsets.UTF_8));
        }
        return record;
    }
    
    /**
     * Extract correlation ID from consumer record
     * 
     * @param record consumer record
     * @return correlation ID if present
     */
    public static Optional<String> extractCorrelationId(ConsumerRecord<?, ?> record) {
        Headers headers = record.headers();
        Header correlationHeader = headers.lastHeader(CORRELATION_ID_KAFKA_HEADER);
        
        if (correlationHeader != null && correlationHeader.value() != null) {
            return Optional.of(new String(correlationHeader.value(), StandardCharsets.UTF_8));
        }
        
        return Optional.empty();
    }
    
    /**
     * Extract correlation ID from producer record
     * 
     * @param record producer record
     * @return correlation ID if present
     */
    public static Optional<String> extractCorrelationId(ProducerRecord<?, ?> record) {
        Headers headers = record.headers();
        Header correlationHeader = headers.lastHeader(CORRELATION_ID_KAFKA_HEADER);
        
        if (correlationHeader != null && correlationHeader.value() != null) {
            return Optional.of(new String(correlationHeader.value(), StandardCharsets.UTF_8));
        }
        
        return Optional.empty();
    }
    
    /**
     * Process consumer record with correlation ID context
     * 
     * @param record consumer record
     * @param processor record processor
     * @param <K> key type
     * @param <V> value type
     * @param <T> result type
     * @return Mono with correlation ID context
     */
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
    
    /**
     * Create producer record with correlation ID from context
     * 
     * @param topic topic name
     * @param key record key
     * @param value record value
     * @param <K> key type
     * @param <V> value type
     * @return Mono of producer record with correlation ID
     */
    public static <K, V> Mono<ProducerRecord<K, V>> createRecordWithCorrelationId(String topic, K key, V value) {
        return CorrelationIdUtils.getOrGenerateCorrelationId()
            .map(correlationId -> {
                ProducerRecord<K, V> record = new ProducerRecord<>(topic, key, value);
                return withCorrelationId(record, correlationId);
            });
    }
    
    /**
     * Create producer record with correlation ID from context and partition
     * 
     * @param topic topic name
     * @param partition partition number
     * @param key record key
     * @param value record value
     * @param <K> key type
     * @param <V> value type
     * @return Mono of producer record with correlation ID
     */
    public static <K, V> Mono<ProducerRecord<K, V>> createRecordWithCorrelationId(
            String topic, Integer partition, K key, V value) {
        return CorrelationIdUtils.getOrGenerateCorrelationId()
            .map(correlationId -> {
                ProducerRecord<K, V> record = new ProducerRecord<>(topic, partition, key, value);
                return withCorrelationId(record, correlationId);
            });
    }
    
    /**
     * Log Kafka message with correlation context
     * 
     * @param operation operation name (produce/consume)
     * @param topic topic name
     * @param correlationId correlation ID
     * @param additionalInfo additional information
     */
    public static void logKafkaOperation(String operation, String topic, String correlationId, String additionalInfo) {
        org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(KafkaCorrelationConfig.class);
        
        try {
            MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, correlationId);
            MDC.put("kafkaOperation", operation);
            MDC.put("kafkaTopic", topic);
            
            logger.info("Kafka {}: topic={}, correlationId={}, info={}", 
                operation, topic, correlationId, additionalInfo);
                
        } finally {
            MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
            MDC.remove("kafkaOperation");
            MDC.remove("kafkaTopic");
        }
    }
}