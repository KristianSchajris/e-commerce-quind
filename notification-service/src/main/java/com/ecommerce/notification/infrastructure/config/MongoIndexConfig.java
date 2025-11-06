package com.ecommerce.notification.infrastructure.config;

import com.ecommerce.notification.infrastructure.persistence.entity.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MongoDB Index Configuration
 * 
 * Creates and manages MongoDB indexes optimized for integer ID operations.
 * Ensures optimal query performance for notification and attempt lookups.
 * 
 * Infrastructure Layer:
 * - Database index management
 * - Query performance optimization
 * - Integer ID index strategies
 */
@Component
@Order(2) // Run after SequenceInitializationConfig
public class MongoIndexConfig implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(MongoIndexConfig.class);
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Creating MongoDB indexes optimized for integer IDs");
        
        try {
            // Create performance indexes for notification queries
            createPerformanceIndexes();
            
            // Create analytical indexes for reporting
            createAnalyticalIndexes();
            
            // Log existing indexes for verification
            logExistingIndexes();
            
            logger.info("MongoDB index creation completed successfully");
        } catch (Exception e) {
            logger.error("Failed to create MongoDB indexes", e);
            throw e;
        }
    }
    
    /**
     * Creates indexes optimized for common query patterns
     */
    private void createPerformanceIndexes() {
        logger.debug("Creating performance indexes");
        
        // Range queries on notification_id for pagination
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("notification_id", org.springframework.data.domain.Sort.Direction.ASC)
                .named("idx_notification_id_asc"));
        
        // Customer notification queries with time-based sorting
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("recipient_user_id", org.springframework.data.domain.Sort.Direction.ASC)
                .on("created_at", org.springframework.data.domain.Sort.Direction.DESC)
                .named("idx_customer_notifications_by_time"));
        
        // Status-based queries for monitoring and alerts
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("status", org.springframework.data.domain.Sort.Direction.ASC)
                .on("updated_at", org.springframework.data.domain.Sort.Direction.DESC)
                .named("idx_status_monitoring"));
        
        // Notification type queries for analytics
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("notification_type", org.springframework.data.domain.Sort.Direction.ASC)
                .on("created_at", org.springframework.data.domain.Sort.Direction.DESC)
                .named("idx_type_analytics"));
        
        logger.debug("Performance indexes created successfully");
    }
    
    /**
     * Creates indexes for analytical and reporting queries
     */
    private void createAnalyticalIndexes() {
        logger.debug("Creating analytical indexes");
        
        // Time-based analytics with compound sorting
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("created_at", org.springframework.data.domain.Sort.Direction.DESC)
                .on("status", org.springframework.data.domain.Sort.Direction.ASC)
                .named("idx_time_analytics"));
        
        // Attempt-based analytics for delivery success rates
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("attempt_count", org.springframework.data.domain.Sort.Direction.ASC)
                .on("status", org.springframework.data.domain.Sort.Direction.ASC)
                .named("idx_attempt_analytics"));
        
        // Channel-specific analytics within attempts array
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("attempts.channel", org.springframework.data.domain.Sort.Direction.ASC)
                .on("attempts.status", org.springframework.data.domain.Sort.Direction.ASC)
                .named("idx_channel_analytics"));
        
        // Provider performance analytics
        mongoTemplate.indexOps(NotificationEntity.class)
            .ensureIndex(new Index()
                .on("attempts.provider", org.springframework.data.domain.Sort.Direction.ASC)
                .on("attempts.attempted_at", org.springframework.data.domain.Sort.Direction.DESC)
                .named("idx_provider_analytics"));
        
        logger.debug("Analytical indexes created successfully");
    }
    
    /**
     * Logs existing indexes for verification and debugging
     */
    private void logExistingIndexes() {
        logger.debug("Listing existing indexes for notifications collection");
        
        List<IndexInfo> indexes = mongoTemplate.indexOps(NotificationEntity.class).getIndexInfo();
        
        for (IndexInfo index : indexes) {
            logger.debug("Index: {} - Keys: {} - Unique: {}", 
                       index.getName(), 
                       index.getIndexFields(), 
                       index.isUnique());
        }
        
        logger.debug("Total indexes: {}", indexes.size());
    }
    
    /**
     * Drops and recreates all custom indexes (useful for migrations)
     */
    public void recreateIndexes() {
        logger.info("Recreating all custom indexes");
        
        try {
            // Drop custom indexes (keep _id index)
            List<IndexInfo> indexes = mongoTemplate.indexOps(NotificationEntity.class).getIndexInfo();
            for (IndexInfo index : indexes) {
                if (!index.getName().equals("_id_")) {
                    mongoTemplate.indexOps(NotificationEntity.class).dropIndex(index.getName());
                    logger.debug("Dropped index: {}", index.getName());
                }
            }
            
            // Recreate indexes
            createPerformanceIndexes();
            createAnalyticalIndexes();
            
            logger.info("Index recreation completed successfully");
        } catch (Exception e) {
            logger.error("Failed to recreate indexes", e);
            throw new RuntimeException("Index recreation failed", e);
        }
    }
}