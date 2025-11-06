package com.ecommerce.payment.application.usecase.base;

/**
 * Use Case Validation Exception
 * 
 * Exception thrown when use case request validation fails.
 * Used by BaseUseCase for standardized validation error handling.
 * 
 * Application Layer:
 * - Use case validation errors
 * - Request validation failures
 * - Standardized error handling
 */
public class UseCaseValidationException extends UseCaseException {
    
    private final String fieldName;
    private final Object fieldValue;
    
    /**
     * Constructor with message only
     * 
     * @param message validation error message
     */
    public UseCaseValidationException(String message) {
        super(message);
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    /**
     * Constructor with field context
     * 
     * @param message validation error message
     * @param fieldName name of the field that failed validation
     * @param fieldValue value of the field that failed validation
     */
    public UseCaseValidationException(String message, String fieldName, Object fieldValue) {
        super(message);
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    /**
     * Constructor with use case context
     * 
     * @param message validation error message
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseValidationException(String message, String useCaseName, String correlationId) {
        super(message, useCaseName, correlationId);
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    /**
     * Constructor with field and use case context
     * 
     * @param message validation error message
     * @param fieldName name of the field that failed validation
     * @param fieldValue value of the field that failed validation
     * @param useCaseName name of the use case
     * @param correlationId correlation ID
     */
    public UseCaseValidationException(String message, String fieldName, Object fieldValue, 
                                    String useCaseName, String correlationId) {
        super(message, useCaseName, correlationId);
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    /**
     * Get field name that failed validation
     * 
     * @return field name or null if not set
     */
    public String getFieldName() {
        return fieldName;
    }
    
    /**
     * Get field value that failed validation
     * 
     * @return field value or null if not set
     */
    public Object getFieldValue() {
        return fieldValue;
    }
    
    @Override
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (fieldName != null) {
            sb.append("[Field: ").append(fieldName);
            if (fieldValue != null) {
                sb.append(", Value: ").append(fieldValue);
            }
            sb.append("] ");
        }
        
        sb.append(super.getFormattedMessage());
        
        return sb.toString();
    }
}