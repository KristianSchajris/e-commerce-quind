package com.ecommerce.payment.application.usecase.base;

/**
 * Use Case Exception
 * 
 * Exception thrown when use case execution fails.
 * Provides context about the use case and request data.
 * 
 * Application Layer:
 * - Use case execution errors
 * - Request context information
 * - Use case identification
 */
public class UseCaseException extends PaymentServiceException {
    
    private final String useCaseName;
    private final Object requestData;
    
    /**
     * Constructor with message only
     * 
     * @param message error message
     */
    public UseCaseException(String message) {
        super(message);
        this.useCaseName = null;
        this.requestData = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message error message
     * @param cause underlying cause
     */
    public UseCaseException(String message, Throwable cause) {
        super(message, cause);
        this.useCaseName = null;
        this.requestData = null;
    }
    
    /**
     * Constructor with use case context
     * 
     * @param message error message
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseException(String message, String useCaseName, String correlationId) {
        super(message, "USE_CASE_ERROR", correlationId);
        this.useCaseName = useCaseName;
        this.requestData = null;
    }
    
    /**
     * Constructor with use case context and request data
     * 
     * @param message error message
     * @param useCaseName name of the use case
     * @param requestData request data that caused the error
     * @param correlationId correlation ID
     */
    public UseCaseException(String message, String useCaseName, Object requestData, String correlationId) {
        super(message, "USE_CASE_ERROR", correlationId);
        this.useCaseName = useCaseName;
        this.requestData = requestData;
    }
    
    /**
     * Constructor with use case context and cause
     * 
     * @param message error message
     * @param cause underlying cause
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseException(String message, Throwable cause, String useCaseName, String correlationId) {
        super(message, cause, "USE_CASE_ERROR", correlationId);
        this.useCaseName = useCaseName;
        this.requestData = null;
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
     * Get request data
     * 
     * @return request data or null if not set
     */
    public Object getRequestData() {
        return requestData;
    }
    
    @Override
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (useCaseName != null) {
            sb.append("[UseCase: ").append(useCaseName).append("] ");
        }
        
        sb.append(super.getFormattedMessage());
        
        return sb.toString();
    }
}