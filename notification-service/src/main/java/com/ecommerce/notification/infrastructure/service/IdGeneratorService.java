package com.ecommerce.notification.infrastructure.service;

import com.ecommerce.notification.infrastructure.persistence.entity.SequenceDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ID Generator Service
 * 
 * Provides thread-safe ID generation for notifications and attempts using MongoDB sequences.
 * Implements batch allocation and caching for improved performance and concurrent access support.
 * 
 * Infrastructure Layer:
 * - ID generation service
 * - Thread-safe operations
 * - Batch allocation and caching
 * - Fallback strategies
 */
@Service
public class IdGeneratorService {
    
    private static final Logger logger = LoggerFactory.getLogger(IdGeneratorService.class);
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Value("${notification.id.batch-size:100}")
    private int batchSize;
    
    @Value("${notification.id.max-retry-attempts:3}")
    private int maxRetryAttempts;
    
    // Thread-safe caches for batch allocation
    private final AtomicLong notificationIdCache = new AtomicLong(0);
    private final AtomicLong attemptIdCache = new AtomicLong(0);
    
    // Volatile fields for batch boundaries
    private volatile long notificationIdMax = 0;
    private volatile long attemptIdMax = 0;
    
    // Synchronization objects for batch allocation
    private final Object notificationBatchLock = new Object();
    private final Object attemptBatchLock = new Object();
    
    /**
     * Generates a unique notification ID using thread-safe batch allocation
     * 
     * @return Long notification ID
     * @throws IdGenerationException if ID generation fails after retries
     */
    public Long generateNotificationId() {
        return generateIdWithBatching(
            notificationIdCache, 
            () -> notificationIdMax, 
            this::allocateNotificationIdBatch,
            notificationBatchLock,
            "notification"
        );
    }
    
    /**
     * Generates a unique attempt ID using thread-safe batch allocation
     * 
     * @return Long attempt ID
     * @throws IdGenerationException if ID generation fails after retries
     */
    public Long generateAttemptId() {
        return generateIdWithBatching(
            attemptIdCache,
            () -> attemptIdMax,
            this::allocateAttemptIdBatch,
            attemptBatchLock,
            "attempt"
        );
    }
    
    /**
     * Generic method for thread-safe ID generation with batch allocation
     */
    private Long generateIdWithBatching(AtomicLong cache, 
                                      java.util.function.Supplier<Long> maxSupplier,
                                      Runnable batchAllocator,
                                      Object batchLock,
                                      String idType) {
        
        long current = cache.incrementAndGet();
        
        // Check if we need to allocate a new batch
        if (current > maxSupplier.get()) {
            synchronized (batchLock) {
                // Double-check pattern to avoid unnecessary batch allocations
                if (current > maxSupplier.get()) {
                    try {
                        batchAllocator.run();
                        logger.debug("Allocated new batch for {} IDs, new max: {}", idType, maxSupplier.get());
                    } catch (Exception e) {
                        logger.error("Failed to allocate new batch for {} IDs", idType, e);
                        // Fallback to single ID generation
                        return generateSingleId(idType);
                    }
                }
            }
        }
        
        return cache.get();
    }
    
    /**
     * Allocates a new batch of notification IDs from the database sequence
     */
    private void allocateNotificationIdBatch() {
        long nextValue = getNextSequenceValue("notification_sequence", batchSize);
        notificationIdCache.set(nextValue - batchSize);
        notificationIdMax = nextValue;
    }
    
    /**
     * Allocates a new batch of attempt IDs from the database sequence
     */
    private void allocateAttemptIdBatch() {
        long nextValue = getNextSequenceValue("attempt_sequence", batchSize);
        attemptIdCache.set(nextValue - batchSize);
        attemptIdMax = nextValue;
    }
    
    /**
     * Performs atomic sequence increment operation in MongoDB
     * 
     * @param sequenceName Name of the sequence to increment
     * @param increment Amount to increment by
     * @return New sequence value after increment
     * @throws IdGenerationException if sequence operation fails
     */
    private Long getNextSequenceValue(String sequenceName, int increment) {
        int attempts = 0;
        Exception lastException = null;
        
        while (attempts < maxRetryAttempts) {
            try {
                Query query = new Query(Criteria.where("_id").is(sequenceName));
                Update update = new Update().inc("sequence_value", increment);
                FindAndModifyOptions options = FindAndModifyOptions.options()
                    .returnNew(true)
                    .upsert(true);
                
                SequenceDocument result = mongoTemplate.findAndModify(
                    query, update, options, SequenceDocument.class, "sequences"
                );
                
                if (result != null) {
                    logger.debug("Successfully incremented sequence '{}' to value: {}", 
                               sequenceName, result.getSequenceValue());
                    return result.getSequenceValue();
                } else {
                    throw new IdGenerationException("Sequence operation returned null result for: " + sequenceName);
                }
                
            } catch (Exception e) {
                attempts++;
                lastException = e;
                logger.warn("Attempt {} failed to get sequence value for '{}': {}", 
                          attempts, sequenceName, e.getMessage());
                
                if (attempts < maxRetryAttempts) {
                    try {
                        // Exponential backoff
                        Thread.sleep(100L * attempts);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IdGenerationException("Interrupted during retry backoff", ie);
                    }
                }
            }
        }
        
        throw new IdGenerationException(
            "Failed to generate sequence value for '" + sequenceName + "' after " + maxRetryAttempts + " attempts", 
            lastException
        );
    }
    
    /**
     * Fallback method for single ID generation when batch allocation fails
     */
    private Long generateSingleId(String idType) {
        logger.warn("Using fallback single ID generation for type: {}", idType);
        
        String sequenceName = idType.equals("notification") ? "notification_sequence" : "attempt_sequence";
        
        try {
            return getNextSequenceValue(sequenceName, 1);
        } catch (Exception e) {
            logger.error("Fallback ID generation failed for type: {}", idType, e);
            // Last resort: use timestamp-based ID (not guaranteed unique but better than failure)
            long timestampId = System.currentTimeMillis();
            logger.warn("Using timestamp-based ID as last resort: {}", timestampId);
            return timestampId;
        }
    }
    
    /**
     * Generates correlation ID maintaining string format for external systems
     * 
     * @return String correlation ID
     */
    public String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Converts internal Long ID to external string representation
     * 
     * @param internalId Internal Long ID
     * @return External string representation
     */
    public String toExternalId(Long internalId) {
        if (internalId == null) {
            throw new IllegalArgumentException("Internal ID cannot be null");
        }
        return String.valueOf(internalId);
    }
    
    /**
     * Converts external string ID to internal Long representation
     * 
     * @param externalId External string ID
     * @return Internal Long representation
     * @throws IllegalArgumentException if external ID format is invalid
     */
    public Long fromExternalId(String externalId) {
        if (externalId == null || externalId.trim().isEmpty()) {
            throw new IllegalArgumentException("External ID cannot be null or empty");
        }
        
        try {
            return Long.parseLong(externalId.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid external ID format: " + externalId, e);
        }
    }
    
    /**
     * Gets current batch size configuration
     */
    public int getBatchSize() {
        return batchSize;
    }
    
    /**
     * Gets current notification ID cache value (for monitoring/debugging)
     */
    public long getCurrentNotificationIdCache() {
        return notificationIdCache.get();
    }
    
    /**
     * Gets current attempt ID cache value (for monitoring/debugging)
     */
    public long getCurrentAttemptIdCache() {
        return attemptIdCache.get();
    }
    
    /**
     * Validates if a string represents a valid external ID format
     * 
     * @param externalId External string ID to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidExternalId(String externalId) {
        if (externalId == null || externalId.trim().isEmpty()) {
            return false;
        }
        
        try {
            Long.parseLong(externalId.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Converts a batch of internal Long IDs to external string representations
     * 
     * @param internalIds Array of internal Long IDs
     * @return Array of external string representations
     */
    public String[] toExternalIds(Long[] internalIds) {
        if (internalIds == null) {
            return new String[0];
        }
        
        String[] externalIds = new String[internalIds.length];
        for (int i = 0; i < internalIds.length; i++) {
            externalIds[i] = toExternalId(internalIds[i]);
        }
        return externalIds;
    }
    
    /**
     * Converts a batch of external string IDs to internal Long representations
     * 
     * @param externalIds Array of external string IDs
     * @return Array of internal Long representations
     * @throws IllegalArgumentException if any external ID format is invalid
     */
    public Long[] fromExternalIds(String[] externalIds) {
        if (externalIds == null) {
            return new Long[0];
        }
        
        Long[] internalIds = new Long[externalIds.length];
        for (int i = 0; i < externalIds.length; i++) {
            internalIds[i] = fromExternalId(externalIds[i]);
        }
        return internalIds;
    }
    
    /**
     * Generates a correlation ID with a specific prefix for external system compatibility
     * 
     * @param prefix Prefix to add to the correlation ID
     * @return Prefixed correlation ID string
     */
    public String generateCorrelationIdWithPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return generateCorrelationId();
        }
        return prefix.trim() + "-" + generateCorrelationId();
    }
    
    /**
     * Converts internal notification ID to external format with type prefix
     * Useful for external APIs that need to distinguish ID types
     * 
     * @param notificationId Internal notification ID
     * @return External ID with "NOTIF-" prefix
     */
    public String toExternalNotificationId(Long notificationId) {
        return "NOTIF-" + toExternalId(notificationId);
    }
    
    /**
     * Converts internal attempt ID to external format with type prefix
     * Useful for external APIs that need to distinguish ID types
     * 
     * @param attemptId Internal attempt ID
     * @return External ID with "ATTEMPT-" prefix
     */
    public String toExternalAttemptId(Long attemptId) {
        return "ATTEMPT-" + toExternalId(attemptId);
    }
    
    /**
     * Extracts internal ID from prefixed external ID
     * 
     * @param prefixedExternalId External ID with prefix (e.g., "NOTIF-12345")
     * @return Internal Long ID
     * @throws IllegalArgumentException if format is invalid
     */
    public Long fromPrefixedExternalId(String prefixedExternalId) {
        if (prefixedExternalId == null || prefixedExternalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Prefixed external ID cannot be null or empty");
        }
        
        String trimmed = prefixedExternalId.trim();
        int dashIndex = trimmed.indexOf('-');
        
        if (dashIndex == -1) {
            // No prefix, treat as regular external ID
            return fromExternalId(trimmed);
        }
        
        String idPart = trimmed.substring(dashIndex + 1);
        return fromExternalId(idPart);
    }
}