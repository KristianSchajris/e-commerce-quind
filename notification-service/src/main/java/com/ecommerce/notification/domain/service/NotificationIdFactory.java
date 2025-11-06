package com.ecommerce.notification.domain.service;

import com.ecommerce.notification.domain.valueobject.NotificationId;

/**
 * Notification ID Factory Domain Service
 * 
 * Domain service interface for generating unique notification identifiers.
 * Abstracts the ID generation mechanism from the domain layer.
 * 
 * Domain Layer:
 * - Domain service interface
 * - ID generation abstraction
 * - Clean architecture compliance
 */
public interface NotificationIdFactory {
    
    /**
     * Generates a new unique NotificationId
     * 
     * @return new NotificationId with unique Long value
     */
    NotificationId generate();
}