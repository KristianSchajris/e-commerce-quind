package com.ecommerce.order.infrastructure.logging;

/**
 * Constants for structured logging across the order service
 */
public final class LoggingConstants {
    
    // MDC Keys
    public static final String CORRELATION_ID = "correlationId";
    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";
    public static final String ORDER_ID = "orderId";
    public static final String PAYMENT_ID = "paymentId";
    public static final String OPERATION = "operation";
    public static final String SERVICE_NAME = "serviceName";
    public static final String METHOD_NAME = "methodName";
    public static final String DURATION_MS = "durationMs";
    public static final String STATUS = "status";
    public static final String ERROR_CODE = "errorCode";
    public static final String ERROR_MESSAGE = "errorMessage";
    
    // Log Markers
    public static final String BUSINESS_EVENT = "BUSINESS_EVENT";
    public static final String TECHNICAL_EVENT = "TECHNICAL_EVENT";
    public static final String SECURITY_EVENT = "SECURITY_EVENT";
    public static final String PERFORMANCE_EVENT = "PERFORMANCE_EVENT";
    public static final String INTEGRATION_EVENT = "INTEGRATION_EVENT";
    
    // Operations
    public static final String CREATE_ORDER = "CREATE_ORDER";
    public static final String UPDATE_ORDER = "UPDATE_ORDER";
    public static final String CANCEL_ORDER = "CANCEL_ORDER";
    public static final String GET_ORDER = "GET_ORDER";
    public static final String LIST_ORDERS = "LIST_ORDERS";
    public static final String PROCESS_PAYMENT_EVENT = "PROCESS_PAYMENT_EVENT";
    public static final String SEND_NOTIFICATION_EVENT = "SEND_NOTIFICATION_EVENT";
    
    // Status
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    
    private LoggingConstants() {
        // Utility class
    }
}