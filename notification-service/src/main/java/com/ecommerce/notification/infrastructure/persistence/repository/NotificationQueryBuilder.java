package com.ecommerce.notification.infrastructure.persistence.repository;

import com.ecommerce.notification.domain.valueobject.NotificationId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification Query Builder
 * 
 * Utility class for building MongoDB queries optimized for integer ID operations.
 * Provides fluent API for constructing complex queries with performance optimizations.
 * 
 * Infrastructure Layer:
 * - Query construction utilities
 * - Integer ID optimizations
 * - Performance-focused query building
 */
@Component
public class NotificationQueryBuilder {
    
    /**
     * Create query for notification ID lookup (optimized for integer IDs)
     * 
     * @param notificationId notification ID
     * @return MongoDB query
     */
    public Query byNotificationId(NotificationId notificationId) {
        return new Query(Criteria.where("notification_id").is(notificationId.value()));
    }
    
    /**
     * Create query for notification ID range (efficient for pagination)
     * 
     * @param startId start notification ID (inclusive)
     * @param endId end notification ID (exclusive)
     * @return MongoDB query with ID range criteria
     */
    public Query byNotificationIdRange(NotificationId startId, NotificationId endId) {
        return new Query(Criteria.where("notification_id")
            .gte(startId.value())
            .lt(endId.value()))
            .with(Sort.by(Sort.Direction.ASC, "notification_id"));
    }
    
    /**
     * Create query for recipient user ID with pagination support
     * 
     * @param recipientUserId recipient user ID
     * @param limit maximum results
     * @param offset results to skip
     * @return MongoDB query with pagination
     */
    public Query byRecipientUserIdWithPagination(Long recipientUserId, int limit, int offset) {
        return new Query(Criteria.where("recipient_user_id").is(recipientUserId))
            .with(Sort.by(Sort.Direction.DESC, "created_at"))
            .limit(limit)
            .skip(offset);
    }
    
    /**
     * Create query for cursor-based pagination using notification ID
     * 
     * @param recipientUserId recipient user ID
     * @param lastNotificationId last notification ID from previous page (null for first page)
     * @param limit maximum results
     * @return MongoDB query for cursor pagination
     */
    public Query byRecipientUserIdCursorPagination(Long recipientUserId, NotificationId lastNotificationId, int limit) {
        Criteria criteria = Criteria.where("recipient_user_id").is(recipientUserId);
        
        if (lastNotificationId != null) {
            criteria = criteria.and("notification_id").gt(lastNotificationId.value());
        }
        
        return new Query(criteria)
            .with(Sort.by(Sort.Direction.ASC, "notification_id"))
            .limit(limit);
    }
    
    /**
     * Create query for notifications by status with time-based sorting
     * 
     * @param status delivery status
     * @param limit maximum results
     * @return MongoDB query
     */
    public Query byStatusWithTimeSort(String status, int limit) {
        return new Query(Criteria.where("status").is(status))
            .with(Sort.by(Sort.Direction.DESC, "updated_at"))
            .limit(limit);
    }
    
    /**
     * Create query for notifications by multiple recipient user IDs (batch lookup)
     * 
     * @param recipientUserIds list of recipient user IDs
     * @param limit maximum results per user
     * @return MongoDB query
     */
    public Query byRecipientUserIds(List<Long> recipientUserIds, int limit) {
        return new Query(Criteria.where("recipient_user_id").in(recipientUserIds))
            .with(Sort.by(Sort.Direction.DESC, "created_at"))
            .limit(limit);
    }
    
    /**
     * Create query for notifications by notification type and time range
     * 
     * @param notificationType notification type
     * @param startTime start time
     * @param endTime end time
     * @return MongoDB query
     */
    public Query byTypeAndTimeRange(String notificationType, LocalDateTime startTime, LocalDateTime endTime) {
        return new Query(Criteria.where("notification_type").is(notificationType)
            .and("created_at").gte(startTime).lte(endTime))
            .with(Sort.by(Sort.Direction.DESC, "created_at"));
    }
    
    /**
     * Create query for failed notifications eligible for retry
     * 
     * @param maxAttempts maximum attempt count
     * @return MongoDB query
     */
    public Query forFailedNotificationsRetry(int maxAttempts) {
        return new Query(Criteria.where("status").is("FAILED")
            .and("attempt_count").lt(maxAttempts))
            .with(Sort.by(Sort.Direction.ASC, "updated_at"));
    }
    
    /**
     * Create query for notification analytics by time period
     * 
     * @param startTime start time
     * @param endTime end time
     * @param groupByField field to group by (e.g., "status", "notification_type")
     * @return MongoDB query
     */
    public Query forAnalyticsByTimePeriod(LocalDateTime startTime, LocalDateTime endTime, String groupByField) {
        return new Query(Criteria.where("created_at").gte(startTime).lte(endTime))
            .with(Sort.by(Sort.Direction.ASC, groupByField, "created_at"));
    }
    
    /**
     * Create query for attempt analytics by channel and provider
     * 
     * @param deliveryChannel delivery channel
     * @param deliveryProvider delivery provider
     * @param startTime start time
     * @param endTime end time
     * @return MongoDB query
     */
    public Query forAttemptAnalytics(String deliveryChannel, String deliveryProvider, 
                                   LocalDateTime startTime, LocalDateTime endTime) {
        return new Query(Criteria.where("attempts")
            .elemMatch(Criteria.where("channel").is(deliveryChannel)
                .and("provider").is(deliveryProvider)
                .and("attempted_at").gte(startTime).lte(endTime)))
            .with(Sort.by(Sort.Direction.DESC, "attempts.attempted_at"));
    }
    
    /**
     * Create query for notifications with specific attempt ID
     * 
     * @param attemptId attempt ID
     * @return MongoDB query
     */
    public Query byAttemptId(Long attemptId) {
        return new Query(Criteria.where("attempts.attempt_id").is(attemptId));
    }
    
    /**
     * Create query for notifications by correlation ID (for migration support)
     * 
     * @param correlationId correlation ID
     * @return MongoDB query
     */
    public Query byCorrelationId(String correlationId) {
        return new Query(Criteria.where("correlation_id").is(correlationId));
    }
    
    /**
     * Create query for batch processing by ID range with specific batch size
     * 
     * @param startId start notification ID (inclusive)
     * @param batchSize number of records to process
     * @return MongoDB query optimized for batch processing
     */
    public Query forBatchProcessing(NotificationId startId, int batchSize) {
        return new Query(Criteria.where("notification_id").gte(startId.value()))
            .with(Sort.by(Sort.Direction.ASC, "notification_id"))
            .limit(batchSize);
    }
    
    /**
     * Create query for performance monitoring - slow notifications
     * 
     * @param maxProcessingTimeMs maximum processing time in milliseconds
     * @return MongoDB query
     */
    public Query forSlowNotifications(int maxProcessingTimeMs) {
        return new Query(Criteria.where("attempts.processing_time_ms").gt(maxProcessingTimeMs))
            .with(Sort.by(Sort.Direction.DESC, "attempts.processing_time_ms"));
    }
    
    /**
     * Create query for notifications requiring cleanup (old completed notifications)
     * 
     * @param cutoffTime cutoff time for cleanup
     * @param statuses statuses to include in cleanup
     * @return MongoDB query
     */
    public Query forCleanup(LocalDateTime cutoffTime, List<String> statuses) {
        return new Query(Criteria.where("status").in(statuses)
            .and("updated_at").lt(cutoffTime))
            .with(Sort.by(Sort.Direction.ASC, "updated_at"));
    }
}