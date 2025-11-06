package com.ecommerce.notification.application.eventhandler;

import com.ecommerce.notification.domain.event.NotificationFailed;
import com.ecommerce.notification.domain.event.NotificationSent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Notification Event Handler
 * 
 * Handles domain events related to notification processing.
 * Provides cross-cutting concerns like logging, metrics, and external integrations.
 * 
 * Application Layer:
 * - Handles domain events
 * - Coordinates with external systems
 * - Manages side effects
 */
@Component
public class NotificationEventHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationEventHandler.class);
    
    /**
     * Handle notification sent event
     * 
     * @param event notification sent event
     */
    @EventListener
    public void handle(NotificationSent event) {
        logger.info("Notification sent successfully - ID: {}", 
            event.getNotificationId());
        
        // Log business event
        logger.info("Business Event: Notification sent for ID: {}", event.getNotificationId());
        
        // Additional processing could include:
        // - Updating metrics
        // - Sending to analytics
        // - Triggering follow-up actions
    }
    
    /**
     * Handle notification failed event
     * 
     * @param event notification failed event
     */
    @EventListener
    public void handle(NotificationFailed event) {
        logger.error("Notification failed - ID: {}", 
            event.getNotificationId());
        
        // Log business event
        logger.error("Business Event: Notification failed for ID: {}", event.getNotificationId());
        
        // Additional processing could include:
        // - Updating error metrics
        // - Triggering retry logic
        // - Alerting operations team
    }
    
    // Removed unused private methods
}