package com.ecommerce.order.infrastructure.outbox;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Outbox Event Entity
 * 
 * Represents an event stored in the outbox table for eventual consistency.
 * Implements the Outbox pattern for reliable event publishing.
 * 
 * Design Patterns Applied:
 * - Outbox Pattern: Ensures reliable event publishing
 * - Entity Pattern: Represents database table structure
 * 
 * Infrastructure Layer:
 * - Part of outbox pattern implementation
 * - Ensures transactional consistency with domain changes
 */
@Table("outbox_events")
public class OutboxEvent {
    
    @Id
    @Column("id")
    private UUID id;
    
    @Column("aggregate_id")
    private String aggregateId;
    
    @Column("aggregate_type")
    private String aggregateType;
    
    @Column("event_type")
    private String eventType;
    
    @Column("event_data")
    private String eventData;
    
    @Column("correlation_id")
    private String correlationId;
    
    @Column("causation_id")
    private String causationId;
    
    @Column("occurred_on")
    private Instant occurredOn;
    
    @Column("processed_at")
    private Instant processedAt;
    
    @Column("status")
    private String status;
    
    @Column("retry_count")
    private Integer retryCount;
    
    @Column("error_message")
    private String errorMessage;
    
    @Column("created_at")
    private Instant createdAt;
    
    /**
     * Default constructor for R2DBC
     */
    public OutboxEvent() {
    }
    
    /**
     * Constructor for new outbox events
     */
    public OutboxEvent(String aggregateId, String aggregateType, String eventType, String eventData,
                      String correlationId, String causationId, Instant occurredOn) {
        this.id = UUID.randomUUID();
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.eventType = eventType;
        this.eventData = eventData;
        this.correlationId = correlationId;
        this.causationId = causationId;
        this.occurredOn = occurredOn;
        this.status = OutboxEventStatus.PENDING.name();
        this.retryCount = 0;
        this.createdAt = Instant.now();
    }
    
    /**
     * Mark event as processed
     */
    public void markAsProcessed() {
        this.status = OutboxEventStatus.PROCESSED.name();
        this.processedAt = Instant.now();
        this.errorMessage = null;
    }
    
    /**
     * Mark event as failed
     * 
     * @param errorMessage error message
     */
    public void markAsFailed(String errorMessage) {
        this.status = OutboxEventStatus.FAILED.name();
        this.errorMessage = errorMessage;
        this.retryCount = (this.retryCount != null) ? this.retryCount + 1 : 1;
    }
    
    /**
     * Check if event can be retried
     * 
     * @param maxRetries maximum number of retries
     * @return true if can be retried
     */
    public boolean canRetry(int maxRetries) {
        return this.retryCount != null && this.retryCount < maxRetries;
    }
    
    /**
     * Check if event is pending
     * 
     * @return true if pending
     */
    public boolean isPending() {
        return OutboxEventStatus.PENDING.name().equals(this.status);
    }
    
    /**
     * Check if event is processed
     * 
     * @return true if processed
     */
    public boolean isProcessed() {
        return OutboxEventStatus.PROCESSED.name().equals(this.status);
    }
    
    /**
     * Check if event is failed
     * 
     * @return true if failed
     */
    public boolean isFailed() {
        return OutboxEventStatus.FAILED.name().equals(this.status);
    }
    
    // Getters and Setters
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getAggregateId() {
        return aggregateId;
    }
    
    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }
    
    public String getAggregateType() {
        return aggregateType;
    }
    
    public void setAggregateType(String aggregateType) {
        this.aggregateType = aggregateType;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public String getEventData() {
        return eventData;
    }
    
    public void setEventData(String eventData) {
        this.eventData = eventData;
    }
    
    public String getCorrelationId() {
        return correlationId;
    }
    
    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
    
    public String getCausationId() {
        return causationId;
    }
    
    public void setCausationId(String causationId) {
        this.causationId = causationId;
    }
    
    public Instant getOccurredOn() {
        return occurredOn;
    }
    
    public void setOccurredOn(Instant occurredOn) {
        this.occurredOn = occurredOn;
    }
    
    public Instant getProcessedAt() {
        return processedAt;
    }
    
    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OutboxEvent that = (OutboxEvent) obj;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("OutboxEvent{id=%s, aggregateId='%s', eventType='%s', status='%s'}",
            id, aggregateId, eventType, status);
    }
    
    /**
     * Outbox Event Status Enumeration
     */
    public enum OutboxEventStatus {
        PENDING,
        PROCESSED,
        FAILED
    }
}