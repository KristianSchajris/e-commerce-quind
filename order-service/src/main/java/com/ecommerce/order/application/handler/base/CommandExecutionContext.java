package com.ecommerce.order.application.handler.base;

import java.time.Instant;
import java.util.Objects;

/**
 * Command Execution Context
 * 
 * Context object that carries execution information throughout command processing.
 * Contains command metadata, correlation information, and execution timing.
 * 
 * Application Layer:
 * - Command execution context management
 * - CQRS command tracking
 * - Auditing and tracing support
 */
public class CommandExecutionContext {
    
    private final String correlationId;
    private final String commandId;
    private final Instant executionTime;
    private final String userId;
    
    /**
     * Constructor for command execution context
     * 
     * @param correlationId correlation ID for tracing
     * @param commandId unique command identifier
     * @param executionTime command execution time
     * @param userId user ID for auditing (can be null)
     */
    public CommandExecutionContext(String correlationId, String commandId, Instant executionTime, String userId) {
        this.correlationId = Objects.requireNonNull(correlationId, "Correlation ID cannot be null");
        this.commandId = Objects.requireNonNull(commandId, "Command ID cannot be null");
        this.executionTime = Objects.requireNonNull(executionTime, "Execution time cannot be null");
        this.userId = userId;
    }
    
    /**
     * Get correlation ID
     * 
     * @return correlation ID
     */
    public String getCorrelationId() {
        return correlationId;
    }
    
    /**
     * Get command ID
     * 
     * @return command ID
     */
    public String getCommandId() {
        return commandId;
    }
    
    /**
     * Get execution time
     * 
     * @return execution time
     */
    public Instant getExecutionTime() {
        return executionTime;
    }
    
    /**
     * Get user ID
     * 
     * @return user ID or null if not available
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Get execution duration up to now
     * 
     * @return duration in milliseconds
     */
    public long getExecutionDurationMs() {
        return Instant.now().toEpochMilli() - executionTime.toEpochMilli();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CommandExecutionContext that = (CommandExecutionContext) o;
        return Objects.equals(correlationId, that.correlationId) &&
               Objects.equals(commandId, that.commandId) &&
               Objects.equals(executionTime, that.executionTime) &&
               Objects.equals(userId, that.userId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(correlationId, commandId, executionTime, userId);
    }
    
    @Override
    public String toString() {
        return "CommandExecutionContext{" +
               "correlationId='" + correlationId + '\'' +
               ", commandId='" + commandId + '\'' +
               ", executionTime=" + executionTime +
               ", userId='" + userId + '\'' +
               ", executionDurationMs=" + getExecutionDurationMs() +
               '}';
    }
}