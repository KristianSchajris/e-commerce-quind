package com.ecommerce.notification.infrastructure.persistence.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Attempt Query Builder
 * 
 * Utility class for building MongoDB queries focused on notification attempts.
 * Optimized for integer attempt ID operations and embedded document queries.
 * 
 * Infrastructure Layer:
 * - Attempt-specific query construction
 * - Embedded document query optimization
 * - Analytics and monitoring queries
 */
@Component
public class AttemptQueryBuilder {
    
    /**
     * Create query for attempt by ID (searches within embedded attempts array)
     * 
     * @param attemptId attempt ID (Long)
     * @return MongoDB query
     */
    public Query byAttemptId(Long attemptId) {
        return new Query(Criteria.where("attempts.attempt_id").is(attemptId));
    }
    
    /**
     * Create query for attempts by ID range (for batch processing)
     * 
     * @param startId start attempt ID (inclusive)
     * @param endId end attempt ID (exclusive)
     * @return MongoDB query
     */
    public Query byAttemptIdRange(Long startId, Long endId) {
        return new Query(Criteria.where("attempts.attempt_id").gte(startId).lt(endId))
            .with(Sort.by(Sort.Direction.ASC, "attempts.attempt_id"));
    }
    
    /**
     * Create query for attempts by delivery channel
     * 
     * @param deliveryChannel delivery channel (EMAIL, SMS, PUSH)
     * @return MongoDB query
     */
    public Query byDeliveryChannel(String deliveryChannel) {
        return new Query(Criteria.where("attempts.channel").is(deliveryChannel))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts by delivery provider
     * 
     * @param deliveryProvider delivery provider name
     * @return MongoDB query
     */
    public Query byDeliveryProvider(String deliveryProvider) {
        return new Query(Criteria.where("attempts.provider").is(deliveryProvider))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts by status
     * 
     * @param status delivery status
     * @return MongoDB query
     */
    public Query byStatus(String status) {
        return new Query(Criteria.where("attempts.status").is(status))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts by error code
     * 
     * @param errorCode error code
     * @return MongoDB query
     */
    public Query byErrorCode(String errorCode) {
        return new Query(Criteria.where("attempts.error_code").is(errorCode))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts by channel and status combination
     * 
     * @param deliveryChannel delivery channel
     * @param status delivery status
     * @return MongoDB query using elemMatch for precise matching
     */
    public Query byChannelAndStatus(String deliveryChannel, String status) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("channel").is(deliveryChannel)
                .and("status").is(status)))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts by provider and time range
     * 
     * @param deliveryProvider delivery provider
     * @param startTime start time
     * @param endTime end time
     * @return MongoDB query
     */
    public Query byProviderAndTimeRange(String deliveryProvider, LocalDateTime startTime, LocalDateTime endTime) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("provider").is(deliveryProvider)
                .and("attempted_at").gte(startTime).lte(endTime)))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for failed attempts with retry eligibility
     * 
     * @param maxRetries maximum retry attempts allowed
     * @return MongoDB query
     */
    public Query forFailedAttemptsEligibleForRetry(int maxRetries) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("status").is("FAILED")
                .and("attempt_number").lt(maxRetries)))
            .with(Sort.by(Sort.Direction.ASC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempt performance analysis
     * 
     * @param minProcessingTime minimum processing time threshold
     * @param deliveryChannel optional delivery channel filter
     * @return MongoDB query
     */
    public Query forPerformanceAnalysis(int minProcessingTime, String deliveryChannel) {
        Criteria criteria = Criteria.where("attempts.processing_time_ms").gte(minProcessingTime);
        
        if (deliveryChannel != null && !deliveryChannel.isEmpty()) {
            criteria = Criteria.where("attempts")
                .elemMatch(Criteria.where("processing_time_ms").gte(minProcessingTime)
                    .and("channel").is(deliveryChannel));
        }
        
        return new Query(criteria)
            .with(Sort.by(Sort.Direction.DESC, "attempts.processing_time_ms"));
    }
    
    /**
     * Create query for attempt success rate analysis by provider
     * 
     * @param deliveryProvider delivery provider
     * @param startTime analysis start time
     * @param endTime analysis end time
     * @return MongoDB query
     */
    public Query forSuccessRateAnalysis(String deliveryProvider, LocalDateTime startTime, LocalDateTime endTime) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("provider").is(deliveryProvider)
                .and("attempted_at").gte(startTime).lte(endTime)))
            .with(Sort.by(Sort.Direction.ASC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempts requiring external message ID correlation
     * 
     * @param externalMessageId external message ID from provider
     * @return MongoDB query
     */
    public Query byExternalMessageId(String externalMessageId) {
        return new Query(Criteria.where("attempts.external_message_id").is(externalMessageId));
    }
    
    /**
     * Create query for attempts by multiple attempt IDs (batch lookup)
     * 
     * @param attemptIds list of attempt IDs
     * @return MongoDB query
     */
    public Query byAttemptIds(List<Long> attemptIds) {
        return new Query(Criteria.where("attempts.attempt_id").in(attemptIds))
            .with(Sort.by(Sort.Direction.ASC, "attempts.attempt_id"));
    }
    
    /**
     * Create query for attempt monitoring - recent failures by channel
     * 
     * @param deliveryChannel delivery channel
     * @param timeThreshold time threshold for "recent"
     * @return MongoDB query
     */
    public Query forRecentFailuresByChannel(String deliveryChannel, LocalDateTime timeThreshold) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("channel").is(deliveryChannel)
                .and("status").is("FAILED")
                .and("attempted_at").gte(timeThreshold)))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for attempt cleanup - old completed attempts
     * 
     * @param cutoffTime cutoff time for cleanup
     * @param completedStatuses list of completed statuses
     * @return MongoDB query
     */
    public Query forAttemptCleanup(LocalDateTime cutoffTime, List<String> completedStatuses) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("status").in(completedStatuses)
                .and("attempted_at").lt(cutoffTime)))
            .with(Sort.by(Sort.Direction.ASC, "attempts.attempted_at"));
    }
    
    /**
     * Create aggregation-friendly query for attempt statistics
     * 
     * @param groupByField field to group statistics by (channel, provider, status)
     * @param startTime statistics start time
     * @param endTime statistics end time
     * @return MongoDB query
     */
    public Query forAttemptStatistics(String groupByField, LocalDateTime startTime, LocalDateTime endTime) {
        return new Query(Criteria.where("attempts.attempted_at").gte(startTime).lte(endTime))
            .with(Sort.by(Sort.Direction.ASC, "attempts." + groupByField));
    }
}