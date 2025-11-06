package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.handler.GetOrderQueryHandler;
import com.ecommerce.order.application.query.GetOrderQuery;
import com.ecommerce.order.application.usecase.base.BaseUseCase;
import com.ecommerce.order.application.usecase.base.UseCaseExecutionContext;
import com.ecommerce.order.application.usecase.base.UseCaseValidationException;
import com.ecommerce.order.domain.aggregate.Order;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Get Order Use Case
 * 
 * Orchestrates the single order retrieval process.
 * Extends BaseUseCase for common functionality.
 * 
 * Design Patterns Applied:
 * - Use Case Pattern: Encapsulates application-specific business rules
 * - Facade Pattern: Provides simplified interface for order retrieval
 * - Single Responsibility Principle: Only handles single order retrieval orchestration
 * 
 * Application Layer:
 * - Coordinates between domain and infrastructure
 * - Implements application-specific logic
 * - Handles cross-cutting concerns
 */
@Service
public class GetOrderUseCase extends BaseUseCase<GetOrderQuery, Order> {
    
    private final GetOrderQueryHandler queryHandler;
    
    /**
     * Constructor with dependency injection
     * 
     * @param queryHandler get order query handler
     */
    public GetOrderUseCase(GetOrderQueryHandler queryHandler) {
        this.queryHandler = Objects.requireNonNull(queryHandler, "Query handler cannot be null");
    }
    
    @Override
    protected void doValidateRequest(GetOrderQuery query) {
        if (query.orderId() == null) {
            throw new UseCaseValidationException("Order ID cannot be null", "orderId", null, 
                getUseCaseName(), null);
        }
        
        if (query.orderId().value() == null) {
            throw new UseCaseValidationException("Order ID value cannot be null", "orderId", 
                query.orderId().value(), getUseCaseName(), null);
        }
    }
    
    @Override
    protected Mono<Order> doExecute(GetOrderQuery query, UseCaseExecutionContext context) {
        logger.debug("Processing get order query for order: {} with correlation ID: {}", 
            query.orderId(), context.getCorrelationId());
        
        return queryHandler.handle(query)
            .doOnNext(order -> logger.debug("Found order: {} for customer: {}", 
                order.getOrderId(), order.getCustomerId()));
    }
    
    @Override
    protected void logSuccessDetails(GetOrderQuery query, Order order, String correlationId) {
        if (order != null) {
            logger.info("Order ID: {} retrieved successfully for customer: {}", 
                query.orderId(), order.getCustomerId());
        } else {
            logger.info("Order ID: {} not found", query.orderId());
        }
    }
    
    @Override
    protected void logErrorDetails(GetOrderQuery query, Throwable error, String correlationId) {
        logger.error("Failed to retrieve order: {} - Error: {}", query.orderId(), error.getMessage());
    }
}