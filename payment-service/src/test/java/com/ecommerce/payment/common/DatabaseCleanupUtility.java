package com.ecommerce.payment.common;

import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;
import java.util.Objects;

/**
 * Utility class for cleaning up databases between tests to ensure test isolation in Payment Service.
 * 
 * This class provides methods to clean up all data from PostgreSQL and MongoDB
 * databases used in payment integration tests, ensuring each test starts with a clean state.
 * 
 * Features:
 * - PostgreSQL table cleanup with proper foreign key handling
 * - MongoDB collection cleanup
 * - Reactive cleanup operations
 * - Error handling and logging
 */
public class DatabaseCleanupUtility {
    
    private final DatabaseClient databaseClient;
    private final ReactiveMongoTemplate mongoTemplate;
    
    public DatabaseCleanupUtility(DatabaseClient databaseClient, ReactiveMongoTemplate mongoTemplate) {
        this.databaseClient = databaseClient;
        this.mongoTemplate = mongoTemplate;
    }
    
    /**
     * Clean up all PostgreSQL tables used in payment tests.
     * 
     * This method truncates all tables in the correct order to handle foreign key constraints.
     * 
     * @return Mono that completes when cleanup is finished
     */
    public Mono<Void> cleanupPostgreSQL() {
        return databaseClient.sql("TRUNCATE TABLE payment_attempts CASCADE")
            .then()
            .then(databaseClient.sql("TRUNCATE TABLE payments CASCADE").then())
            .then(databaseClient.sql("TRUNCATE TABLE payment_events CASCADE").then())
            .then(databaseClient.sql("TRUNCATE TABLE processed_events CASCADE").then())
            .onErrorResume(error -> {
                // Log error but don't fail the test
                System.err.println("Error cleaning up PostgreSQL: " + error.getMessage());
                return Mono.empty();
            });
    }
    
    /**
     * Clean up all MongoDB collections used in payment tests.
     * 
     * This method removes all documents from all collections used in the payment service.
     * 
     * @return Mono that completes when cleanup is finished
     */
    public Mono<Void> cleanupMongoDB() {
        return mongoTemplate.getCollectionNames()
            .filter(Objects::nonNull)
            .flatMap(collectionName -> {
                Objects.requireNonNull(collectionName, "Collection name cannot be null");
                return mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(), collectionName);
            })
            .then()
            .onErrorResume(error -> {
                // Log error but don't fail the test
                System.err.println("Error cleaning up MongoDB: " + error.getMessage());
                return Mono.empty();
            });
    }
    
    /**
     * Clean up all databases (PostgreSQL and MongoDB).
     * 
     * @return Mono that completes when all cleanup is finished
     */
    public Mono<Void> cleanupAll() {
        return cleanupPostgreSQL()
            .then(cleanupMongoDB());
    }
    
    /**
     * Reset database sequences to ensure consistent ID generation in tests.
     * 
     * @return Mono that completes when sequences are reset
     */
    public Mono<Void> resetSequences() {
        return databaseClient.sql("ALTER SEQUENCE IF EXISTS payment_attempts_id_seq RESTART WITH 1")
            .then()
            .onErrorResume(error -> {
                // Log error but don't fail the test
                System.err.println("Error resetting sequences: " + error.getMessage());
                return Mono.empty();
            });
    }
    
    /**
     * Perform complete database cleanup including sequences.
     * 
     * @return Mono that completes when all cleanup and reset is finished
     */
    public Mono<Void> performCompleteCleanup() {
        return cleanupAll()
            .then(resetSequences());
    }
}