package com.ecommerce.notification.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Sequence Document Entity
 * 
 * MongoDB document entity for sequence management and ID generation.
 * Provides thread-safe sequential ID allocation for notifications and attempts.
 * 
 * Infrastructure Layer:
 * - Database entity representation
 * - MongoDB document mapping
 * - Sequence management concerns
 */
@Document(collection = "sequences")
public class SequenceDocument {
    
    @Id
    private String id;
    
    @Field("sequence_value")
    private Long sequenceValue;
    
    // Constructors
    public SequenceDocument() {}
    
    public SequenceDocument(String id, Long sequenceValue) {
        this.id = id;
        this.sequenceValue = sequenceValue;
    }
    
    // Factory methods for different sequence types
    public static SequenceDocument createNotificationSequence() {
        return new SequenceDocument("notification_sequence", 1000L);
    }
    
    public static SequenceDocument createAttemptSequence() {
        return new SequenceDocument("attempt_sequence", 2000L);
    }
    
    // Getters and Setters
    public String getId() { 
        return id; 
    }
    
    public void setId(String id) { 
        this.id = id; 
    }
    
    public Long getSequenceValue() { 
        return sequenceValue; 
    }
    
    public void setSequenceValue(Long sequenceValue) { 
        this.sequenceValue = sequenceValue; 
    }
    
    @Override
    public String toString() {
        return "SequenceDocument{" +
                "id='" + id + '\'' +
                ", sequenceValue=" + sequenceValue +
                '}';
    }
}