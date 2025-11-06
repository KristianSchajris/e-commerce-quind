package com.ecommerce.notification.infrastructure.persistence.mapper.base;

/**
 * Entity Mapping Exception
 * 
 * Exception thrown when entity mapping operations fail.
 * Used by BaseEntityMapper for standardized mapping error handling.
 * 
 * Infrastructure Layer:
 * - Entity mapping errors
 * - Conversion failures
 * - Standardized error handling
 */
public class EntityMappingException extends RuntimeException {
    
    private final Class<?> sourceType;
    private final Class<?> targetType;
    
    /**
     * Constructor with message only
     * 
     * @param message mapping error message
     */
    public EntityMappingException(String message) {
        super(message);
        this.sourceType = null;
        this.targetType = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message mapping error message
     * @param cause underlying cause
     */
    public EntityMappingException(String message, Throwable cause) {
        super(message, cause);
        this.sourceType = null;
        this.targetType = null;
    }
    
    /**
     * Constructor with type context
     * 
     * @param message mapping error message
     * @param sourceType source type being mapped from
     * @param targetType target type being mapped to
     */
    public EntityMappingException(String message, Class<?> sourceType, Class<?> targetType) {
        super(message);
        this.sourceType = sourceType;
        this.targetType = targetType;
    }
    
    /**
     * Constructor with type context and cause
     * 
     * @param message mapping error message
     * @param cause underlying cause
     * @param sourceType source type being mapped from
     * @param targetType target type being mapped to
     */
    public EntityMappingException(String message, Throwable cause, Class<?> sourceType, Class<?> targetType) {
        super(message, cause);
        this.sourceType = sourceType;
        this.targetType = targetType;
    }
    
    /**
     * Get source type
     * 
     * @return source type or null if not set
     */
    public Class<?> getSourceType() {
        return sourceType;
    }
    
    /**
     * Get target type
     * 
     * @return target type or null if not set
     */
    public Class<?> getTargetType() {
        return targetType;
    }
    
    /**
     * Get formatted error message with type context
     * 
     * @return formatted error message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (sourceType != null || targetType != null) {
            sb.append("[");
            if (sourceType != null) {
                sb.append("From: ").append(sourceType.getSimpleName());
            }
            if (targetType != null) {
                if (sourceType != null) {
                    sb.append(", ");
                }
                sb.append("To: ").append(targetType.getSimpleName());
            }
            sb.append("] ");
        }
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return "EntityMappingException{" +
               "message='" + getMessage() + '\'' +
               ", sourceType=" + (sourceType != null ? sourceType.getSimpleName() : null) +
               ", targetType=" + (targetType != null ? targetType.getSimpleName() : null) +
               '}';
    }
}