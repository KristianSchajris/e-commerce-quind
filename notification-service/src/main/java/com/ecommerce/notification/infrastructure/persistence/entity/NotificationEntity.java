package com.ecommerce.notification.infrastructure.persistence.entity;

import com.ecommerce.notification.domain.valueobject.DeliveryStatus;
import com.ecommerce.notification.domain.valueobject.NotificationType;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Notification Entity
 * 
 * MongoDB document entity for notification persistence.
 * Maps domain notification aggregate to database representation.
 * Migrated from String to Long IDs for improved performance.
 * 
 * Infrastructure Layer:
 * - Database entity representation
 * - MongoDB document mapping
 * - Persistence concerns
 */
@Document(collection = "notifications")
public class NotificationEntity {
    
    @Id
    private Long id;
    
    @Field("notification_id")
    private Long notificationId;
    
    @Field("recipient_email")
    private String recipientEmail;
    
    @Field("recipient_phone")
    private String recipientPhone;
    
    @Field("recipient_name")
    private String recipientName;
    
    @Field("recipient_user_id")
    private Long recipientUserId;
    
    @Field("notification_type")
    private NotificationType notificationType;
    
    @Field("subject")
    private String subject;
    
    @Field("content")
    private String content;
    
    @Field("template_data")
    private Map<String, Object> templateData;
    
    @Field("status")
    private DeliveryStatus status;
    
    @Field("order_id")
    private String orderId;
    
    @Field("correlation_id")
    private String correlationId;
    
    @Field("preferred_channels")
    private String[] preferredChannels;
    
    @Field("attempt_count")
    private int attemptCount;
    
    @Field("attempts")
    private List<NotificationAttemptEntity> attempts;
    
    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Field("updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public NotificationEntity() {}
    
    public NotificationEntity(Long notificationId, String recipientEmail, String recipientPhone, 
                            String recipientName, Long recipientUserId, NotificationType notificationType,
                            String subject, String content, Map<String, Object> templateData,
                            DeliveryStatus status, String orderId, String correlationId,
                            String[] preferredChannels, int attemptCount, 
                            List<NotificationAttemptEntity> attempts) {
        this.notificationId = notificationId;
        this.recipientEmail = recipientEmail;
        this.recipientPhone = recipientPhone;
        this.recipientName = recipientName;
        this.recipientUserId = recipientUserId;
        this.notificationType = notificationType;
        this.subject = subject;
        this.content = content;
        this.templateData = templateData;
        this.status = status;
        this.orderId = orderId;
        this.correlationId = correlationId;
        this.preferredChannels = preferredChannels;
        this.attemptCount = attemptCount;
        this.attempts = attempts;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    
    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    
    public String getRecipientPhone() { return recipientPhone; }
    public void setRecipientPhone(String recipientPhone) { this.recipientPhone = recipientPhone; }
    
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    
    public Long getRecipientUserId() { return recipientUserId; }
    public void setRecipientUserId(Long recipientUserId) { this.recipientUserId = recipientUserId; }
    
    public NotificationType getNotificationType() { return notificationType; }
    public void setNotificationType(NotificationType notificationType) { this.notificationType = notificationType; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public Map<String, Object> getTemplateData() { return templateData; }
    public void setTemplateData(Map<String, Object> templateData) { this.templateData = templateData; }
    
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    
    public String[] getPreferredChannels() { return preferredChannels; }
    public void setPreferredChannels(String[] preferredChannels) { this.preferredChannels = preferredChannels; }
    
    public int getAttemptCount() { return attemptCount; }
    public void setAttemptCount(int attemptCount) { this.attemptCount = attemptCount; }
    
    public List<NotificationAttemptEntity> getAttempts() { return attempts; }
    public void setAttempts(List<NotificationAttemptEntity> attempts) { this.attempts = attempts; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}