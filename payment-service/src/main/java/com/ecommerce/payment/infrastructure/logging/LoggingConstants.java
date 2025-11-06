package com.ecommerce.payment.infrastructure.logging;

/**
 * Constants for structured logging across the payment service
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
    public static final String PAYMENT_AMOUNT = "paymentAmount";
    public static final String PAYMENT_METHOD = "paymentMethod";
    public static final String EXTERNAL_PAYMENT_ID = "externalPaymentId";
    
    // Log Markers
    public static final String BUSINESS_EVENT = "BUSINESS_EVENT";
    public static final String TECHNICAL_EVENT = "TECHNICAL_EVENT";
    public static final String SECURITY_EVENT = "SECURITY_EVENT";
    public static final String PERFORMANCE_EVENT = "PERFORMANCE_EVENT";
    public static final String INTEGRATION_EVENT = "INTEGRATION_EVENT";
    public static final String FRAUD_EVENT = "FRAUD_EVENT";
    
    // Operations
    public static final String PROCESS_PAYMENT = "PROCESS_PAYMENT";
    public static final String REFUND_PAYMENT = "REFUND_PAYMENT";
    public static final String VALIDATE_PAYMENT = "VALIDATE_PAYMENT";
    public static final String GET_PAYMENT = "GET_PAYMENT";
    public static final String LIST_PAYMENTS = "LIST_PAYMENTS";
    public static final String PROCESS_ORDER_EVENT = "PROCESS_ORDER_EVENT";
    public static final String SEND_PAYMENT_EVENT = "SEND_PAYMENT_EVENT";
    public static final String EXTERNAL_PAYMENT_CALL = "EXTERNAL_PAYMENT_CALL";
    
    // Status
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String PENDING = "PENDING";
    public static final String CANCELLED = "CANCELLED";
    
    private LoggingConstants() {
        // Utility class
    }
}