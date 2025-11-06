package com.ecommerce.notification.application.usecase.base;

/**
 * Use Case Business Exception
 * 
 * Exception thrown when business rule violations occur during use case execution.
 * Used for expected business errors that should be handled gracefully.
 * 
 * Application Layer:
 * - Business rule violations
 * - Expected business errors
 * - Domain constraint violations
 */
public class UseCaseBusinessException extends RuntimeException {
    
    private final String useCaseName;
    private final String correlationId;
    private final String errorCode;
    
    /**
     * Constructor with message and error code
     * 
     * @param message business error message
     * @param errorCode business error code
     */
    public UseCaseBusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.useCaseName = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with message, error code and cause
     * 
     * @param message business error message
     * @param errorCode business error code
     * @param cause underlying cause
     */
    public UseCaseBusinessException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.useCaseName = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with use case context
     * 
     * @param message business error message
     * @param errorCode business error code
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseBusinessException(String message, String errorCode, String useCaseName, String correlationId) {
        super(message);
        this.errorCode = errorCode;
        this.useCaseName = useCaseName;
        this.correlationId = correlationId;
    }
    
    /**
     * Constructor with use case context and cause
     * 
     * @param message business error message
     * @param errorCode business error code
     * @param cause underlying cause
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseBusinessException(String message, String errorCode, Throwable cause, String useCaseName, String correlationId) {
        super(message, cause);
        this.errorCode = errorCode;
        this.useCaseName = useCaseName;
        this.correlationId = correlationId;
    }
    
    /**
     * Get error code
     * 
     * @return business error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get use case name
     * 
     * @return use case name or null if not set
     */
    public String getUseCaseName() {
        return useCaseName;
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
     * Get formatted error message with use case context
     * 
     * @return formatted error message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (useCaseName != null || correlationId != null) {
            sb.append("[");
            if (useCaseName != null) {
                sb.append("UseCase: ").append(useCaseName);
            }
            if (correlationId != null) {
                if (useCaseName != null) {
                    sb.append(", ");
                }
                sb.append("CorrelationId: ").append(correlationId);
            }
            sb.append("] ");
        }
        
        if (errorCode != null) {
            sb.append("[").append(errorCode).append("] ");
        }
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return "UseCaseBusinessException{" +
               "message='" + getMessage() + '\'' +
               ", errorCode='" + errorCode + '\'' +
               ", useCaseName='" + useCaseName + '\'' +
               ", correlationId='" + correlationId + '\'' +
               '}';
    }
}