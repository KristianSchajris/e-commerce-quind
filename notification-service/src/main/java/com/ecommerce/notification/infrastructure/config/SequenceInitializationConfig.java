package com.ecommerce.notification.infrastructure.config;

import com.ecommerce.notification.infrastructure.persistence.entity.SequenceDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

/**
 * Sequence Initialization Configuration
 * 
 * Initializes MongoDB sequence collections and documents for ID generation.
 * Creates necessary indexes and initial sequence values on application startup.
 * 
 * Infrastructure Layer:
 * - Database initialization
 * - Sequence collection setup
 * - Index creation
 */
@Component
public class SequenceInitializationConfig implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(SequenceInitializationConfig.class);
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing sequence collections and indexes");
        
        try {
            // Create indexes for sequence collection
            createSequenceIndexes();
            
            // Initialize sequence documents
            initializeSequenceDocuments();
            
            logger.info("Sequence initialization completed successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize sequence collections", e);
            throw e;
        }
    }
    
    /**
     * Creates indexes for the sequence collection to optimize lookups
     */
    private void createSequenceIndexes() {
        logger.debug("Creating indexes for sequences collection");
        
        // Create unique index on sequence ID for fast lookups
        mongoTemplate.indexOps(SequenceDocument.class)
            .ensureIndex(new Index().on("_id", org.springframework.data.domain.Sort.Direction.ASC).unique());
        
        // Create indexes for notification collection optimized for integer IDs
        createNotificationIndexes();
        
        logger.debug("Sequence indexes created successfully");
    }
    
    /**
     * Creates indexes for the notification collection optimized for integer IDs
     */
    private void createNotificationIndexes() {
        logger.debug("Creating indexes for notifications collection");
        
        // Primary index on notification_id (Long) for fast lookups
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index().on("notification_id", org.springframework.data.domain.Sort.Direction.ASC).unique());
        
        // Index on recipient_user_id (Long) for customer-based queries
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index().on("recipient_user_id", org.springframework.data.domain.Sort.Direction.ASC));
        
        // Compound index for status and created_at for efficient status-based queries with sorting
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index()
                .on("status", org.springframework.data.domain.Sort.Direction.ASC)
                .on("created_at", org.springframework.data.domain.Sort.Direction.DESC));
        
        // Compound index for recipient_user_id and created_at for user notification history
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index()
                .on("recipient_user_id", org.springframework.data.domain.Sort.Direction.ASC)
                .on("created_at", org.springframework.data.domain.Sort.Direction.DESC));
        
        // Index on notification_type for type-based queries
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index().on("notification_type", org.springframework.data.domain.Sort.Direction.ASC));
        
        // Index on attempts.attempt_id for fast attempt lookups
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index().on("attempts.attempt_id", org.springframework.data.domain.Sort.Direction.ASC));
        
        // Compound index for attempts by status and channel
        mongoTemplate.indexOps("notifications")
            .ensureIndex(new Index()
                .on("attempts.status", org.springframework.data.domain.Sort.Direction.ASC)
                .on("attempts.channel", org.springframework.data.domain.Sort.Direction.ASC));
        
        logger.debug("Notification indexes created successfully");
    }
    
    /**
     * Initializes sequence documents with starting values if they don't exist
     */
    private void initializeSequenceDocuments() {
        logger.debug("Initializing sequence documents");
        
        // Initialize notification sequence
        initializeSequenceIfNotExists("notification_sequence", 1000L);
        
        // Initialize attempt sequence  
        initializeSequenceIfNotExists("attempt_sequence", 2000L);
        
        logger.debug("Sequence documents initialized successfully");
    }
    
    /**
     * Creates a sequence document with the given ID and initial value if it doesn't exist
     */
    private void initializeSequenceIfNotExists(String sequenceId, Long initialValue) {
        Query query = new Query(Criteria.where("_id").is(sequenceId));
        SequenceDocument existingSequence = mongoTemplate.findOne(query, SequenceDocument.class);
        
        if (existingSequence == null) {
            SequenceDocument newSequence = new SequenceDocument(sequenceId, initialValue);
            mongoTemplate.save(newSequence);
            logger.info("Created sequence '{}' with initial value: {}", sequenceId, initialValue);
        } else {
            logger.debug("Sequence '{}' already exists with value: {}", sequenceId, existingSequence.getSequenceValue());
        }
    }
}