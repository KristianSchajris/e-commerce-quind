package com.ecommerce.payment.common;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for all integration tests in the Payment Service.
 * 
 * Provides common infrastructure setup using Testcontainers for:
 * - PostgreSQL database for transactional data
 * - MongoDB for event store and audit logs
 * - Apache Kafka for event messaging
 * - Redis for caching and distributed coordination
 * 
 * Features:
 * - Container lifecycle management with reuse for performance
 * - Dynamic property configuration for test containers
 * - Database cleanup utilities between tests
 * - Common test data setup and teardown
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestPropertySource(properties = {
    "spring.r2dbc.url=r2dbc:postgresql://localhost:${postgresql.port}/testdb",
    "spring.data.mongodb.uri=mongodb://localhost:${mongodb.port}/testdb",
    "spring.kafka.bootstrap-servers=localhost:${kafka.port}",
    "spring.data.redis.host=localhost",
    "spring.data.redis.port=${redis.port}",
    "logging.level.com.ecommerce=DEBUG",
    "logging.level.org.testcontainers=INFO"
})
public abstract class IntegrationTestBase {
    
    // PostgreSQL container for transactional data
    @Container
    static PostgreSQLContainer<?> postgresql = TestContainerConfiguration.createPostgreSQLContainer();
    
    // MongoDB container for event store
    @Container
    static MongoDBContainer mongodb = TestContainerConfiguration.createMongoDBContainer();
    
    // Kafka container for event messaging
    @Container
    static KafkaContainer kafka = TestContainerConfiguration.createKafkaContainer();
    
    // Redis container for caching
    @Container
    static GenericContainer<?> redis = TestContainerConfiguration.createRedisContainer();
    
    @Autowired(required = false)
    private DatabaseClient databaseClient;
    
    @Autowired(required = false)
    private ReactiveMongoTemplate mongoTemplate;
    
    private DatabaseCleanupUtility cleanupUtility;
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL configuration
        registry.add("postgresql.port", postgresql::getFirstMappedPort);
        registry.add("spring.r2dbc.url", () -> 
            "r2dbc:postgresql://" + postgresql.getHost() + ":" + postgresql.getFirstMappedPort() + "/" + postgresql.getDatabaseName());
        registry.add("spring.r2dbc.username", postgresql::getUsername);
        registry.add("spring.r2dbc.password", postgresql::getPassword);
        
        // MongoDB configuration
        registry.add("mongodb.port", mongodb::getFirstMappedPort);
        registry.add("spring.data.mongodb.uri", () -> 
            "mongodb://" + mongodb.getHost() + ":" + mongodb.getFirstMappedPort() + "/testdb");
        
        // Kafka configuration
        registry.add("kafka.port", kafka::getFirstMappedPort);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.producer.bootstrap-servers", kafka::getBootstrapServers);
        
        // Redis configuration
        registry.add("redis.port", redis::getFirstMappedPort);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }
    
    @BeforeEach
    void setUpIntegrationTest() {
        // Initialize cleanup utility if database clients are available
        if (databaseClient != null && mongoTemplate != null) {
            cleanupUtility = new DatabaseCleanupUtility(databaseClient, mongoTemplate);
            // Clean up databases before each test
            cleanupDatabases();
        }
        
        // Call template method for subclass setup
        setUpTest();
    }
    
    /**
     * Template method for subclasses to perform additional setup.
     * Override this method to add custom setup logic.
     */
    protected void setUpTest() {
        // Default implementation does nothing
    }
    
    /**
     * Clean up all databases to ensure test isolation.
     * This method is called before each test to ensure a clean state.
     */
    protected void cleanupDatabases() {
        if (cleanupUtility != null) {
            cleanupUtility.performCompleteCleanup().block();
        }
    }
    
    /**
     * Get the database cleanup utility for manual cleanup operations.
     * 
     * @return DatabaseCleanupUtility instance
     */
    protected DatabaseCleanupUtility getCleanupUtility() {
        return cleanupUtility;
    }
    
    /**
     * Get PostgreSQL container for direct database access if needed.
     */
    protected static PostgreSQLContainer<?> getPostgreSQLContainer() {
        return postgresql;
    }
    
    /**
     * Get MongoDB container for direct database access if needed.
     */
    protected static MongoDBContainer getMongoDBContainer() {
        return mongodb;
    }
    
    /**
     * Get Kafka container for direct messaging access if needed.
     */
    protected static KafkaContainer getKafkaContainer() {
        return kafka;
    }
    
    /**
     * Get Redis container for direct cache access if needed.
     */
    protected static GenericContainer<?> getRedisContainer() {
        return redis;
    }
}