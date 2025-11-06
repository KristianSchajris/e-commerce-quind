package com.ecommerce.payment.common;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Centralized configuration for test containers used across all integration tests in Payment Service.
 * 
 * Provides factory methods for creating standardized container instances with:
 * - Consistent configuration across all test classes
 * - Container reuse for performance optimization
 * - Standardized image versions and settings
 * - Resource management and cleanup
 */
public final class TestContainerConfiguration {
    
    // Container image versions
    private static final String POSTGRES_IMAGE = "postgres:15-alpine";
    private static final String MONGODB_IMAGE = "mongo:7.0";
    private static final String KAFKA_IMAGE = "confluentinc/cp-kafka:7.4.0";
    private static final String REDIS_IMAGE = "redis:7-alpine";
    
    // Container ports
    private static final int POSTGRES_PORT = 5432;
    private static final int MONGODB_PORT = 27017;
    private static final int KAFKA_PORT = 9093;
    private static final int REDIS_PORT = 6379;
    
    private TestContainerConfiguration() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Creates a PostgreSQL container for payment transactional data storage.
     * 
     * @return Configured PostgreSQL container
     */
    @SuppressWarnings("resource") // Container lifecycle managed by test framework
    public static PostgreSQLContainer<?> createPostgreSQLContainer() {
        return new PostgreSQLContainer<>(POSTGRES_IMAGE)
            .withDatabaseName("payment_testdb")
            .withUsername("payment_test")
            .withPassword("payment_test")
            .withReuse(true)
            .withExposedPorts(POSTGRES_PORT);
    }
    
    /**
     * Creates a MongoDB container for payment event store and document storage.
     * 
     * @return Configured MongoDB container
     */
    @SuppressWarnings("resource") // Container lifecycle managed by test framework
    public static MongoDBContainer createMongoDBContainer() {
        return new MongoDBContainer(MONGODB_IMAGE)
            .withReuse(true)
            .withExposedPorts(MONGODB_PORT);
    }
    
    /**
     * Creates a Kafka container for payment event messaging.
     * 
     * @return Configured Kafka container
     */
    @SuppressWarnings("resource") // Container lifecycle managed by test framework
    public static KafkaContainer createKafkaContainer() {
        return new KafkaContainer(DockerImageName.parse(KAFKA_IMAGE))
            .withReuse(true)
            .withExposedPorts(KAFKA_PORT);
    }
    
    /**
     * Creates a Redis container for payment caching and distributed coordination.
     * 
     * @return Configured Redis container
     */
    @SuppressWarnings("resource") // Container lifecycle managed by test framework
    public static GenericContainer<?> createRedisContainer() {
        return new GenericContainer<>(REDIS_IMAGE)
            .withExposedPorts(REDIS_PORT)
            .withReuse(true)
            .withCommand("redis-server", "--appendonly", "yes");
    }
}