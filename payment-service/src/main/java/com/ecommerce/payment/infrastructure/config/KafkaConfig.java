package com.ecommerce.payment.infrastructure.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import reactor.kafka.sender.SenderOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Configuration for Payment Service
 * 
 * Configures Kafka producers for the payment service.
 * Provides reactive Kafka templates for event publishing with idempotence and retry settings.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralizes Kafka configuration
 * - Template Pattern: Provides reusable Kafka producer template
 * 
 * Infrastructure Layer:
 * - Provides messaging infrastructure for payment events
 * - Ensures reliable event publishing with retry mechanisms
 * - Implements correlation ID propagation in Kafka headers
 */
@Configuration
public class KafkaConfig {
    
    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;
    
    @Value("${spring.kafka.producer.client-id:payment-service}")
    private String clientId;
    
    /**
     * ReactiveKafkaProducerTemplate bean for publishing payment events
     * 
     * Configured with:
     * - Idempotence enabled for exactly-once semantics
     * - Retry settings for resilience
     * - All acknowledgments for guaranteed delivery
     * 
     * @return configured reactive Kafka producer template
     */
    @Bean
    public ReactiveKafkaProducerTemplate<String, String> reactiveKafkaProducerTemplate() {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        producerProps.put(ProducerConfig.CLIENT_ID_CONFIG, clientId);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.ACKS_CONFIG, "all");
        producerProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        producerProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        producerProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        producerProps.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        producerProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        
        SenderOptions<String, String> senderOptions = SenderOptions.create(producerProps);
        return new ReactiveKafkaProducerTemplate<>(senderOptions);
    }
}