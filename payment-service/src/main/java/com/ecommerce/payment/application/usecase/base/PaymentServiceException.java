package com.ecommerce.payment.application.usecase.base;

/**
 * Payment Service Exception
 * 
 * Base exception class for all payment service exceptions.
 * Provides common functionality for error handling and context information.
 * 
 * Application Layer:
 * - Base exception for payment service
 * - Common error handling functionality
 * - Context information support
 */
public abstract class PaymentServiceException extends RuntimeException {
    
    private final String errorCode;
    private final String correlationId;
    
    /**
     * Constructor with message only
     * 
     * @param message error message
     */
    protected PaymentServiceException(String message) {
        super(message);
        this.errorCode = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message error message
     * @param cause underlying cause
     */
    protected PaymentServiceException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with error code and correlation ID
     * 
     * @param message error message
     * @param errorCode error code
     * @param correlationId correlation ID
     */
    protected PaymentServiceException(String message, String errorCode, String correlationId) {
        super(message);
        this.errorCode = errorCode;
        this.correlationId = correlationId;
    }
    
    /**
     * Constructor with error code, correlation ID and cause
     * 
     * @param message error message
     * @param cause underlying cause
     * @param errorCode error code
     * @param correlationId correlation ID
     */
    protected PaymentServiceException(String message, Throwable cause, String errorCode, String correlationId) {
        super(message, cause);
        this.errorCode = errorCode;
        this.correlationId = correlationId;
    }
    
    /**
     * Get error code
     * 
     * @return error code or null if not set
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get correlation ID
     * 
     * @return correlation ID or null if not set
     */
    public String getCorrelationId() {
        return correlationId;
    }
    
    /**
     * Get formatted error message with context
     * 
     * @return formatted error message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (errorCode != null || correlationId != null) {
            sb.append("[");
            if (errorCode != null) {
                sb.append("ErrorCode: ").append(errorCode);
            }
            if (correlationId != null) {
                if (errorCode != null) {
                    sb.append(", ");
                }
                sb.append("CorrelationId: ").append(correlationId);
            }
            sb.append("] ");
        }
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
               "message='" + getMessage() + '\'' +
               ", errorCode='" + errorCode + '\'' +
               ", correlationId='" + correlationId + '\'' +
               '}';
    }
}