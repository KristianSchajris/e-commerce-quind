package com.ecommerce.gateway.infrastructure.logging;

/**
 * Constants for structured logging across the API gateway
 */
public final class LoggingConstants {
    
    // MDC Keys
    public static final String CORRELATION_ID = "correlationId";
    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";
    public static final String REQUEST_ID = "requestId";
    public static final String OPERATION = "operation";
    public static final String SERVICE_NAME = "serviceName";
    public static final String METHOD_NAME = "methodName";
    public static final String DURATION_MS = "durationMs";
    public static final String STATUS = "status";
    public static final String ERROR_CODE = "errorCode";
    public static final String ERROR_MESSAGE = "errorMessage";
    public static final String HTTP_METHOD = "httpMethod";
    public static final String REQUEST_PATH = "requestPath";
    public static final String HTTP_STATUS = "httpStatus";
    public static final String CLIENT_IP = "clientIp";
    public static final String USER_AGENT = "userAgent";
    public static final String TARGET_SERVICE = "targetService";
    public static final String RATE_LIMIT_KEY = "rateLimitKey";
    
    // Log Markers
    public static final String BUSINESS_EVENT = "BUSINESS_EVENT";
    public static final String TECHNICAL_EVENT = "TECHNICAL_EVENT";
    public static final String SECURITY_EVENT = "SECURITY_EVENT";
    public static final String PERFORMANCE_EVENT = "PERFORMANCE_EVENT";
    public static final String INTEGRATION_EVENT = "INTEGRATION_EVENT";
    public static final String ACCESS_EVENT = "ACCESS_EVENT";
    public static final String RATE_LIMIT_EVENT = "RATE_LIMIT_EVENT";
    
    // Operations
    public static final String ROUTE_REQUEST = "ROUTE_REQUEST";
    public static final String AUTHENTICATE_REQUEST = "AUTHENTICATE_REQUEST";
    public static final String RATE_LIMIT_CHECK = "RATE_LIMIT_CHECK";
    public static final String CIRCUIT_BREAKER_CHECK = "CIRCUIT_BREAKER_CHECK";
    public static final String LOAD_BALANCE = "LOAD_BALANCE";
    public static final String HEALTH_CHECK = "HEALTH_CHECK";
    public static final String CORS_CHECK = "CORS_CHECK";
    
    // Status
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String BLOCKED = "BLOCKED";
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final String CIRCUIT_OPEN = "CIRCUIT_OPEN";
    
    // Services
    public static final String ORDER_SERVICE = "order-service";
    public static final String PAYMENT_SERVICE = "payment-service";
    public static final String NOTIFICATION_SERVICE = "notification-service";
    
    private LoggingConstants() {
        // Utility class
    }
}