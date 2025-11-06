package com.ecommerce.notification.infrastructure.logging;

/**
 * Constants for structured logging across the notification service
 */
public final class LoggingConstants {
    
    // MDC Keys
    public static final String CORRELATION_ID = "correlationId";
    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";
    public static final String ORDER_ID = "orderId";
    public static final String PAYMENT_ID = "paymentId";
    public static final String NOTIFICATION_ID = "notificationId";
    public static final String OPERATION = "operation";
    public static final String SERVICE_NAME = "serviceName";
    public static final String METHOD_NAME = "methodName";
    public static final String DURATION_MS = "durationMs";
    public static final String STATUS = "status";
    public static final String ERROR_CODE = "errorCode";
    public static final String ERROR_MESSAGE = "errorMessage";
    public static final String NOTIFICATION_TYPE = "notificationType";
    public static final String NOTIFICATION_CHANNEL = "notificationChannel";
    public static final String RECIPIENT = "recipient";
    
    // Log Markers
    public static final String BUSINESS_EVENT = "BUSINESS_EVENT";
    public static final String TECHNICAL_EVENT = "TECHNICAL_EVENT";
    public static final String SECURITY_EVENT = "SECURITY_EVENT";
    public static final String PERFORMANCE_EVENT = "PERFORMANCE_EVENT";
    public static final String INTEGRATION_EVENT = "INTEGRATION_EVENT";
    public static final String DELIVERY_EVENT = "DELIVERY_EVENT";
    
    // Operations
    public static final String SEND_NOTIFICATION = "SEND_NOTIFICATION";
    public static final String PROCESS_ORDER_EVENT = "PROCESS_ORDER_EVENT";
    public static final String PROCESS_PAYMENT_EVENT = "PROCESS_PAYMENT_EVENT";
    public static final String EMAIL_DELIVERY = "EMAIL_DELIVERY";
    public static final String SMS_DELIVERY = "SMS_DELIVERY";
    public static final String PUSH_DELIVERY = "PUSH_DELIVERY";
    public static final String GET_NOTIFICATION = "GET_NOTIFICATION";
    public static final String LIST_NOTIFICATIONS = "LIST_NOTIFICATIONS";
    public static final String RETRY_NOTIFICATION = "RETRY_NOTIFICATION";
    
    // Status
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String PENDING = "PENDING";
    public static final String DELIVERED = "DELIVERED";
    public static final String FAILED_DELIVERY = "FAILED_DELIVERY";
    public static final String RETRY = "RETRY";
    
    // Notification Types
    public static final String ORDER_CONFIRMATION = "ORDER_CONFIRMATION";
    public static final String PAYMENT_SUCCESS = "PAYMENT_SUCCESS";
    public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String ORDER_CANCELLED = "ORDER_CANCELLED";
    
    // Channels
    public static final String EMAIL = "EMAIL";
    public static final String SMS = "SMS";
    public static final String PUSH = "PUSH";
    
    private LoggingConstants() {
        // Utility class
    }
}