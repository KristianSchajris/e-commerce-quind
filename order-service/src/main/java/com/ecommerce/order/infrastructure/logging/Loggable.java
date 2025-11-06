package com.ecommerce.order.infrastructure.logging;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods for automatic logging
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Loggable {
    
    /**
     * Operation name for logging (optional)
     */
    String operation() default "";
    
    /**
     * Whether to log method parameters (default: false for security)
     */
    boolean logParameters() default false;
    
    /**
     * Whether to log return value (default: false for security)
     */
    boolean logReturnValue() default false;
}