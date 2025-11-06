package com.ecommerce.notification.infrastructure.persistence;

import com.ecommerce.notification.domain.event.DomainEvent;
import com.ecommerce.notification.infrastructure.logging.LoggingConstants;
import com.ecommerce.notification.infrastructure.logging.StructuredLogger;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Objects;

/**
 * MongoDB implementation of the Event Store for Notification Service
 */
@Repository
public class MongoEventStore implements EventStore {
    
    private final ReactiveMongoTemplate mongoTemplate;
    private final ObjectMapper objectMapper;
    private final StructuredLogger logger = new StructuredLogger(MongoEventStore.class);
    
    private static final String EVENTS_COLLECTION = "notification_events";
    private static final String SNAPSHOTS_COLLECTION = "notification_snapshots";
    
    public MongoEventStore(ReactiveMongoTemplate mongoTemplate, ObjectMapper objectMapper) {
        this.mongoTemplate = mongoTemplate;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public Mono<Void> saveEvent(DomainEvent event) {
        long startTime = System.currentTimeMillis();
        
        return Mono.fromCallable(() -> {
                EventDocument eventDoc = createEventDocument(event);
                Objects.requireNonNull(eventDoc, "Event document cannot be null");
                return eventDoc;
            })
            .flatMap(eventDoc -> {
                @SuppressWarnings("null")
                var savedDoc = mongoTemplate.save(eventDoc, EVENTS_COLLECTION);
                return savedDoc;
            })
            .doOnSuccess(saved -> {
                long duration = System.currentTimeMillis() - startTime;
                logger.logTechnicalEvent(
                    "SAVE_NOTIFICATION_EVENT",
                    LoggingConstants.SUCCESS,
                    duration,
                    "Notification event saved: {} for aggregate: {} version: {}",
                    event.getEventType(),
                    event.getAggregateId(),
                    event.getVersion()
                );
            })
            .doOnError(error -> {
                logger.logError(
                    "SAVE_NOTIFICATION_EVENT",
                    error.getClass().getSimpleName(),
                    error.getMessage(),
                    error
                );
            })
            .then();
    }
    
    @Override
    public Mono<Void> saveEvents(Flux<DomainEvent> events) {
        long startTime = System.currentTimeMillis();
        
        return events
            .map(event -> {
                EventDocument eventDoc = createEventDocument(event);
                Objects.requireNonNull(eventDoc, "Event document cannot be null");
                return eventDoc;
            })
            .collectList()
            .filter(eventDocs -> eventDocs != null && !eventDocs.isEmpty())
            .flatMap(eventDocs -> {
                Objects.requireNonNull(eventDocs, "Event documents list cannot be null");
                return mongoTemplate.insertAll(eventDocs)
                    .collectList()
                    .doOnSuccess(saved -> {
                        long duration = System.currentTimeMillis() - startTime;
                        logger.logTechnicalEvent(
                            "SAVE_NOTIFICATION_EVENTS_BATCH",
                            LoggingConstants.SUCCESS,
                            duration,
                            "Batch of {} notification events saved",
                            eventDocs.size()
                        );
                    });
            })
            .switchIfEmpty(Mono.empty())
            .then();
    }
    
    @Override
    public Flux<DomainEvent> getEvents(String aggregateId) {
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId))
            .with(Sort.by(Sort.Direction.ASC, "version"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsAfterVersion(String aggregateId, Long afterVersion) {
        Objects.requireNonNull(afterVersion, "After version cannot be null");
        
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId)
            .and("version").gt(afterVersion))
            .with(Sort.by(Sort.Direction.ASC, "version"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsBetweenVersions(String aggregateId, Long fromVersion, Long toVersion) {
        Objects.requireNonNull(fromVersion, "From version cannot be null");
        Objects.requireNonNull(toVersion, "To version cannot be null");
        
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId)
            .and("version").gte(fromVersion).lte(toVersion))
            .with(Sort.by(Sort.Direction.ASC, "version"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Mono<Long> getLatestVersion(String aggregateId) {
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId))
            .with(Sort.by(Sort.Direction.DESC, "version"))
            .limit(1);
        
        return mongoTemplate.findOne(query, EventDocument.class, EVENTS_COLLECTION)
            .map(eventDoc -> {
                Long version = eventDoc.getVersion();
                return Objects.requireNonNull(version, "Event version cannot be null");
            })
            .defaultIfEmpty(0L);
    }
    
    @Override
    public Mono<Boolean> hasEvents(String aggregateId) {
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId)).limit(1);
        return mongoTemplate.exists(query, EVENTS_COLLECTION);
    }
    
    @Override
    public Mono<Void> saveSnapshot(String aggregateId, String snapshot, Long version) {
        SnapshotDocument snapshotDoc = new SnapshotDocument(
            aggregateId, snapshot, version, Instant.now()
        );
        
        return mongoTemplate.save(snapshotDoc, SNAPSHOTS_COLLECTION)
            .doOnSuccess(saved -> {
                logger.logTechnicalEvent(
                    "SAVE_NOTIFICATION_SNAPSHOT",
                    LoggingConstants.SUCCESS,
                    0,
                    "Notification snapshot saved for aggregate: {} at version: {}",
                    aggregateId,
                    version
                );
            })
            .then();
    }
    
    @Override
    public Mono<AggregateSnapshot> getLatestSnapshot(String aggregateId) {
        Query query = new Query(Criteria.where("aggregateId").is(aggregateId))
            .with(Sort.by(Sort.Direction.DESC, "version"))
            .limit(1);
        
        return mongoTemplate.findOne(query, SnapshotDocument.class, SNAPSHOTS_COLLECTION)
            .map(doc -> new AggregateSnapshot(
                doc.getAggregateId(),
                doc.getSnapshotData(),
                doc.getVersion(),
                doc.getCreatedAt()
            ));
    }
    
    @Override
    public Mono<Void> deleteAggregate(String aggregateId) {
        Mono<Void> deleteEvents = mongoTemplate.remove(
            new Query(Criteria.where("aggregateId").is(aggregateId)), 
            EVENTS_COLLECTION
        ).then();
        
        Mono<Void> deleteSnapshots = mongoTemplate.remove(
            new Query(Criteria.where("aggregateId").is(aggregateId)), 
            SNAPSHOTS_COLLECTION
        ).then();
        
        return Mono.when(deleteEvents, deleteSnapshots);
    }
    
    @Override
    public Flux<DomainEvent> getEventsByCorrelationId(String correlationId) {
        Query query = new Query(Criteria.where("correlationId").is(correlationId))
            .with(Sort.by(Sort.Direction.ASC, "occurredOn"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsByOrderId(String orderId) {
        Query query = new Query(Criteria.where("orderId").is(orderId))
            .with(Sort.by(Sort.Direction.ASC, "occurredOn"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsByPaymentId(String paymentId) {
        Query query = new Query(Criteria.where("paymentId").is(paymentId))
            .with(Sort.by(Sort.Direction.ASC, "occurredOn"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsByNotificationType(String notificationType) {
        Query query = new Query(Criteria.where("notificationType").is(notificationType))
            .with(Sort.by(Sort.Direction.ASC, "occurredOn"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    @Override
    public Flux<DomainEvent> getEventsByChannel(String channel) {
        Query query = new Query(Criteria.where("channel").is(channel))
            .with(Sort.by(Sort.Direction.ASC, "occurredOn"));
        
        return mongoTemplate.find(query, EventDocument.class, EVENTS_COLLECTION)
            .map(this::toDomainEvent);
    }
    
    private EventDocument createEventDocument(DomainEvent event) {
        try {
            String eventData = objectMapper.writeValueAsString(event);
            return new EventDocument(
                event.getEventId(),
                event.getAggregateId(),
                event.getEventType(),
                event.getVersion(),
                event.getOccurredOn(),
                event.getCorrelationId(),
                event.getUserId(),
                extractOrderId(event),
                extractPaymentId(event),
                extractNotificationType(event),
                extractChannel(event),
                eventData
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize notification event: " + event.getEventId(), e);
        }
    }
    
    private String extractOrderId(DomainEvent event) {
        // Extract orderId from event for indexing
        try {
            String eventData = objectMapper.writeValueAsString(event);
            var node = objectMapper.readTree(eventData);
            return node.has("orderId") ? node.get("orderId").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    private String extractPaymentId(DomainEvent event) {
        // Extract paymentId from event for indexing
        try {
            String eventData = objectMapper.writeValueAsString(event);
            var node = objectMapper.readTree(eventData);
            return node.has("paymentId") ? node.get("paymentId").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    private String extractNotificationType(DomainEvent event) {
        // Extract notificationType from event for indexing
        try {
            String eventData = objectMapper.writeValueAsString(event);
            var node = objectMapper.readTree(eventData);
            return node.has("notificationType") ? node.get("notificationType").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    private String extractChannel(DomainEvent event) {
        // Extract channel from event for indexing
        try {
            String eventData = objectMapper.writeValueAsString(event);
            var node = objectMapper.readTree(eventData);
            return node.has("channel") ? node.get("channel").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    private DomainEvent toDomainEvent(EventDocument eventDoc) {
        try {
            return objectMapper.readValue(eventDoc.getEventData(), DomainEvent.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize payment event: " + eventDoc.getEventId(), e);
        }
    }
    
    /**
     * MongoDB document for storing notification events
     */
    public static class EventDocument {
        private String eventId;
        private String aggregateId;
        private String eventType;
        private Long version;
        private Instant occurredOn;
        private String correlationId;
        private String userId;
        private String orderId; // For notification-order correlation
        private String paymentId; // For notification-payment correlation
        private String notificationType; // For analytics by notification type
        private String channel; // For analytics by delivery channel
        private String eventData;
        
        public EventDocument() {}
        
        public EventDocument(
            String eventId, 
            String aggregateId, 
            String eventType, 
            Long version,
            Instant occurredOn, 
            String correlationId, 
            String userId, 
            String orderId,
            String paymentId,
            String notificationType,
            String channel,
            String eventData
        ) {
            this.eventId = eventId;
            this.aggregateId = aggregateId;
            this.eventType = eventType;
            this.version = version;
            this.occurredOn = occurredOn;
            this.correlationId = correlationId;
            this.userId = userId;
            this.orderId = orderId;
            this.paymentId = paymentId;
            this.notificationType = notificationType;
            this.channel = channel;
            this.eventData = eventData;
        }
        
        // Getters and setters
        public String getEventId() { return eventId; }
        public void setEventId(String eventId) { this.eventId = eventId; }
        
        public String getAggregateId() { return aggregateId; }
        public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }
        
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }
        
        public Long getVersion() { return version; }
        public void setVersion(Long version) { this.version = version; }
        
        public Instant getOccurredOn() { return occurredOn; }
        public void setOccurredOn(Instant occurredOn) { this.occurredOn = occurredOn; }
        
        public String getCorrelationId() { return correlationId; }
        public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
        
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        
        public String getPaymentId() { return paymentId; }
        public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
        
        public String getNotificationType() { return notificationType; }
        public void setNotificationType(String notificationType) { this.notificationType = notificationType; }
        
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        
        public String getEventData() { return eventData; }
        public void setEventData(String eventData) { this.eventData = eventData; }
    }
    
    /**
     * MongoDB document for storing notification snapshots
     */
    public static class SnapshotDocument {
        private String aggregateId;
        private String snapshotData;
        private Long version;
        private Instant createdAt;
        
        public SnapshotDocument() {}
        
        public SnapshotDocument(String aggregateId, String snapshotData, Long version, Instant createdAt) {
            this.aggregateId = aggregateId;
            this.snapshotData = snapshotData;
            this.version = version;
            this.createdAt = createdAt;
        }
        
        // Getters and setters
        public String getAggregateId() { return aggregateId; }
        public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }
        
        public String getSnapshotData() { return snapshotData; }
        public void setSnapshotData(String snapshotData) { this.snapshotData = snapshotData; }
        
        public Long getVersion() { return version; }
        public void setVersion(Long version) { this.version = version; }
        
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}