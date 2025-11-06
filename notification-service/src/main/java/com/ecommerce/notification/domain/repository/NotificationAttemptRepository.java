package com.ecommerce.notification.domain.repository;

import com.ecommerce.notification.domain.entity.NotificationAttempt;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Notification Attempt Repository Interface
 * 
 * Domain repository interface for notification attempt queries.
 * Provides specialized operations for attempt-based analytics and monitoring.
 * 
 * Domain Layer:
 * - Defines attempt repository contract
 * - Attempt-focused operations
 * - Technology-agnostic interface
 */
public interface NotificationAttemptRepository {
    
    /**
     * Find attempt by ID
     * 
     * @param attemptId attempt identifier (Long)
     * @return attempt if found
     */
    Mono<NotificationAttempt> findById(Long attemptId);
    
    /**
     * Find attempts by notification ID
     * 
     * @param notificationId notification identifier
     * @return attempts for notification
     */
    Flux<NotificationAttempt> findByNotificationId(NotificationId notificationId);
    
    /**
     * Find attempts by delivery channel
     * 
     * @param deliveryChannel delivery channel (EMAIL, SMS, PUSH)
     * @return attempts for channel
     */
    Flux<NotificationAttempt> findByDeliveryChannel(String deliveryChannel);
    
    /**
     * Find attempts by delivery provider
     * 
     * @param deliveryProvider delivery provider name
     * @return attempts for provider
     */
    Flux<NotificationAttempt> findByDeliveryProvider(String deliveryProvider);
    
    /**
     * Find attempts by status
     * 
     * @param status delivery status
     * @return attempts with status
     */
    Flux<NotificationAttempt> findByStatus(String status);
    
    /**
     * Find failed attempts by error code
     * 
     * @param errorCode error code
     * @return failed attempts with error code
     */
    Flux<NotificationAttempt> findByErrorCode(String errorCode);
    
    /**
     * Find attempts by ID range for batch processing
     * 
     * @param startId start attempt ID (inclusive)
     * @param endId end attempt ID (exclusive)
     * @return attempts in ID range
     */
    Flux<NotificationAttempt> findByIdRange(Long startId, Long endId);
    
    /**
     * Find attempts by delivery channel and status
     * 
     * @param deliveryChannel delivery channel
     * @param status delivery status
     * @return attempts matching criteria
     */
    Flux<NotificationAttempt> findByDeliveryChannelAndStatus(String deliveryChannel, String status);
    
    /**
     * Find attempts by provider and time range
     * 
     * @param deliveryProvider delivery provider
     * @param startTime start time (ISO string)
     * @param endTime end time (ISO string)
     * @return attempts in time range for provider
     */
    Flux<NotificationAttempt> findByProviderAndTimeRange(String deliveryProvider, String startTime, String endTime);
    
    /**
     * Count attempts by delivery channel
     * 
     * @param deliveryChannel delivery channel
     * @return count of attempts
     */
    Mono<Long> countByDeliveryChannel(String deliveryChannel);
    
    /**
     * Count attempts by status
     * 
     * @param status delivery status
     * @return count of attempts
     */
    Mono<Long> countByStatus(String status);
    
    /**
     * Count failed attempts by error code
     * 
     * @param errorCode error code
     * @return count of failed attempts
     */
    Mono<Long> countByErrorCode(String errorCode);
}