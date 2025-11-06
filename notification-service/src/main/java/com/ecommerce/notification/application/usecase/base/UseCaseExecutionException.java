package com.ecommerce.notification.application.usecase.base;

/**
 * Use Case Execution Exception
 * 
 * Exception thrown when unexpected errors occur during use case execution.
 * Used for wrapping unexpected technical errors that should be logged and handled.
 * 
 * Application Layer:
 * - Unexpected execution errors
 * - Technical error wrapping
 * - System error handling
 */
public class UseCaseExecutionException extends RuntimeException {
    
    private final String useCaseName;
    private final String correlationId;
    
    /**
     * Constructor with message only
     * 
     * @param message execution error message
     */
    public UseCaseExecutionException(String message) {
        super(message);
        this.useCaseName = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message execution error message
     * @param cause underlying cause
     */
    public UseCaseExecutionException(String message, Throwable cause) {
        super(message, cause);
        this.useCaseName = null;
        this.correlationId = null;
    }
    
    /**
     * Constructor with use case context
     * 
     * @param message execution error message
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseExecutionException(String message, String useCaseName, String correlationId) {
        super(message);
        this.useCaseName = useCaseName;
        this.correlationId = correlationId;
    }
    
    /**
     * Constructor with use case context and cause
     * 
     * @param message execution error message
     * @param cause underlying cause
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseExecutionException(String message, Throwable cause, String useCaseName, String correlationId) {
        super(message, cause);
        this.useCaseName = useCaseName;
        this.correlationId = correlationId;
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
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return "UseCaseExecutionException{" +
               "message='" + getMessage() + '\'' +
               ", useCaseName='" + useCaseName + '\'' +
               ", correlationId='" + correlationId + '\'' +
               '}';
    }
}