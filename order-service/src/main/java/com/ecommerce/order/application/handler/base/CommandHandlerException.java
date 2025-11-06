package com.ecommerce.order.application.handler.base;

import com.ecommerce.order.application.usecase.base.OrderServiceException;

/**
 * Command Handler Exception
 * 
 * Exception thrown when command handler execution fails.
 * Provides context about the command type and command data.
 * 
 * Application Layer:
 * - Command handler execution errors
 * - CQRS command processing failures
 * - Command context information
 */
public class CommandHandlerException extends OrderServiceException {
    
    private final String commandType;
    private final Object commandData;
    
    /**
     * Constructor with message only
     * 
     * @param message error message
     */
    public CommandHandlerException(String message) {
        super(message);
        this.commandType = null;
        this.commandData = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message error message
     * @param cause underlying cause
     */
    public CommandHandlerException(String message, Throwable cause) {
        super(message, cause);
        this.commandType = null;
        this.commandData = null;
    }
    
    /**
     * Constructor with command context
     * 
     * @param message error message
     * @param commandType type of the command
     * @param correlationId correlation ID
     */
    public CommandHandlerException(String message, String commandType, String correlationId) {
        super(message, "COMMAND_HANDLER_ERROR", correlationId);
        this.commandType = commandType;
        this.commandData = null;
    }
    
    /**
     * Constructor with command context and data
     * 
     * @param message error message
     * @param commandType type of the command
     * @param commandData command data that caused the error
     * @param correlationId correlation ID
     */
    public CommandHandlerException(String message, String commandType, Object commandData, String correlationId) {
        super(message, "COMMAND_HANDLER_ERROR", correlationId);
        this.commandType = commandType;
        this.commandData = commandData;
    }
    
    /**
     * Constructor with command context and cause
     * 
     * @param message error message
     * @param cause underlying cause
     * @param commandType type of the command
     * @param correlationId correlation ID
     */
    public CommandHandlerException(String message, Throwable cause, String commandType, String correlationId) {
        super(message, cause, "COMMAND_HANDLER_ERROR", correlationId);
        this.commandType = commandType;
        this.commandData = null;
    }
    
    /**
     * Get command type
     * 
     * @return command type or null if not set
     */
    public String getCommandType() {
        return commandType;
    }
    
    /**
     * Get command data
     * 
     * @return command data or null if not set
     */
    public Object getCommandData() {
        return commandData;
    }
    
    @Override
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (commandType != null) {
            sb.append("[CommandType: ").append(commandType).append("] ");
        }
        
        sb.append(super.getFormattedMessage());
        
        return sb.toString();
    }
}