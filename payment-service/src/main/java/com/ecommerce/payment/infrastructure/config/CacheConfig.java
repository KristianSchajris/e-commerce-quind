package com.ecommerce.payment.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Cache Configuration for Payment Service
 * 
 * Configures Redis integration with connection pooling for payment data caching.
 * Provides reactive Redis templates with proper serialization for payment objects.
 * 
 * Design Patterns Applied:
 * - Configuration Pattern: Centralizes cache configuration
 * - Template Pattern: Provides reusable Redis operations
 * - Serialization Strategy Pattern: Configures JSON serialization
 * 
 * Infrastructure Layer:
 * - Provides caching infrastructure for payment data
 * - Implements connection pooling for performance
 * - Ensures proper serialization of payment domain objects
 */
@Configuration
public class CacheConfig {
    
    @Value("${spring.redis.host:localhost}")
    private String redisHost;
    
    @Value("${spring.redis.port:6379}")
    private int redisPort;
    
    @Value("${spring.redis.database:1}")
    private int redisDatabase;
    
    @Value("${spring.redis.password:}")
    private String redisPassword;
    
    /**
     * Redis Connection Factory with connection pooling
     * 
     * Configured with:
     * - Lettuce connection factory for reactive support
     * - Connection pooling for performance
     * - Database separation for payment service
     * 
     * @return configured Redis connection factory
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(redisHost, redisPort);
        factory.setDatabase(redisDatabase);
        
        if (redisPassword != null && !redisPassword.trim().isEmpty()) {
            factory.setPassword(redisPassword);
        }
        
        // Connection pooling is configured via application.yml:
        // spring.redis.lettuce.pool.max-active, max-idle, min-idle
        
        return factory;
    }
    
    /**
     * Reactive Redis Template for payment service operations
     * 
     * Configured with:
     * - String serializer for keys
     * - JSON serializer for values
     * - Support for Java time types
     * 
     * @param connectionFactory Redis connection factory
     * @return configured reactive Redis template
     */
    @Bean
    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        
        // Configure serializers
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        StringRedisSerializer valueSerializer = new StringRedisSerializer();
        
        // Build serialization context
        RedisSerializationContext<String, String> serializationContext = 
            RedisSerializationContext.<String, String>newSerializationContext()
                .key(keySerializer)
                .value(valueSerializer)
                .hashKey(keySerializer)
                .hashValue(valueSerializer)
                .build();
        
        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
    
    /**
     * Object Mapper for JSON serialization of payment objects
     * 
     * Configured with:
     * - Java time module for proper date/time handling
     * - Payment domain object serialization support
     * 
     * @return configured object mapper
     */
    @Bean
    public ObjectMapper cacheObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        
        // Configure for payment domain objects
        mapper.findAndRegisterModules();
        
        return mapper;
    }
    
    /**
     * Reactive Redis Template for complex object serialization
     * 
     * Uses JSON serialization for storing complex payment objects.
     * 
     * @param connectionFactory Redis connection factory
     * @return configured reactive Redis template for objects
     */
    @Bean
    public ReactiveRedisTemplate<String, Object> reactiveRedisObjectTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        
        // Configure serializers
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer valueSerializer = 
            new GenericJackson2JsonRedisSerializer(cacheObjectMapper());
        
        // Build serialization context
        RedisSerializationContext<String, Object> serializationContext = 
            RedisSerializationContext.<String, Object>newSerializationContext()
                .key(keySerializer)
                .value(valueSerializer)
                .hashKey(keySerializer)
                .hashValue(valueSerializer)
                .build();
        
        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
}