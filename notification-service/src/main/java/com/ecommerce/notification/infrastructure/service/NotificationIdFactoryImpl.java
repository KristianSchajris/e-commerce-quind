package com.ecommerce.notification.infrastructure.service;

import com.ecommerce.notification.domain.service.NotificationIdFactory;
import com.ecommerce.notification.domain.valueobject.NotificationId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Notification ID Factory Implementation
 * 
 * Infrastructure implementation of NotificationIdFactory using IdGeneratorService.
 * Provides unique Long-based notification IDs through sequence generation.
 * 
 * Infrastructure Layer:
 * - Domain service implementation
 * - ID generation integration
 * - Sequence-based ID allocation
 */
@Service
public class NotificationIdFactoryImpl implements NotificationIdFactory {
    
    @Autowired
    private IdGeneratorService idGeneratorService;
    
    /**
     * Generates a new unique NotificationId using sequence-based ID generation
     * 
     * @return new NotificationId with unique Long value
     */
    @Override
    public NotificationId generate() {
        Long generatedId = idGeneratorService.generateNotificationId();
        return NotificationId.of(generatedId);
    }
}