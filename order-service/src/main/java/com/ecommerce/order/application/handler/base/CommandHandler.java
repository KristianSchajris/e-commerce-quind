package com.ecommerce.order.application.handler.base;

import reactor.core.publisher.Mono;

/**
 * Command Handler Interface
 * 
 * Generic interface that defines the contract for all command handlers in the order service.
 * Implements CQRS pattern for write operations with type-safe command handling.
 * 
 * Application Layer:
 * - Command handler contract definition
 * - CQRS write side operations
 * - Type-safe command processing
 * 
 * @param <C> Command type
 */
public interface CommandHandler<C> {
    
    /**
     * Handle the command and return the result
     * 
     * @param command the command to handle
     * @return reactive result of command processing
     */
    Mono<Object> handle(C command);
}