package com.ecommerce.notification.infrastructure.provider.base;

import com.ecommerce.notification.infrastructure.provider.NotificationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.Random;
import java.util.UUID;

/**
 * Base Notification Provider Abstract Class
 * 
 * Provides common functionality for all notification providers including:
 * - Standard logging and error handling
 * - Processing time simulation
 * - External ID generation
 * - Request validation
 * - Common error handling patterns
 * 
 * Infrastructure Layer:
 * - Base provider implementation
 * - Common provider functionality
 * - Template method pattern implementation
 */
public abstract class BaseNotificationProvider implements NotificationProvider {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final Random random = new Random();
    
    private final NotificationProviderConfig config;
    
    /**
     * Constructor with provider configuration
     * 
     * @param config provider configuration
     */
    protected BaseNotificationProvider(NotificationProviderConfig config) {
        this.config = config;
        logger.info("Initialized {} provider for channel: {}", getProviderName(), getSupportedChannel());
    }
    
    @Override
    public final Mono<NotificationSendResult> sendNotification(NotificationSendRequest request) {
        logger.info("Sending {} notification to: {} via {}", 
            getSupportedChannel(), getRecipientIdentifier(request), getProviderName());
        
        return Mono.fromCallable(() -> {
            // Validate request
            validateRequest(request);
            
            // Simulate processing time
            int processingTime = simulateProcessingTime();
            
            try {
                Thread.sleep(processingTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return handleInterruption(processingTime);
            }
            
            // Delegate to specific implementation
            return doSendNotification(request, processingTime);
        })
        .doOnSuccess(result -> logResult(request, result))
        .doOnError(error -> logger.error("{} provider error for recipient: {}", 
            getProviderName(), getRecipientIdentifier(request), error))
        .onErrorResume(throwable -> Mono.just(handleError(throwable, 0)));
    }
    
    @Override
    public final Mono<Boolean> isHealthy() {
        return Mono.fromCallable(() -> {
            // Simulate health check with provider-specific success rate
            double healthRate = getHealthCheckSuccessRate();
            boolean healthy = random.nextDouble() < healthRate;
            
            logger.debug("{} health check: {}", getProviderName(), healthy ? "HEALTHY" : "UNHEALTHY");
            return healthy;
        })
        .onErrorReturn(false);
    }
    
    /**
     * Validate notification send request
     * 
     * @param request notification send request
     * @throws ProviderValidationException if request is invalid
     */
    protected void validateRequest(NotificationSendRequest request) {
        if (request == null) {
            throw new ProviderValidationException("Request cannot be null");
        }
        
        if (request.notificationId() == null || request.notificationId().trim().isEmpty()) {
            throw new ProviderValidationException("Notification ID is required");
        }
        
        if (request.subject() == null || request.subject().trim().isEmpty()) {
            throw new ProviderValidationException("Subject is required");
        }
        
        if (request.content() == null || request.content().trim().isEmpty()) {
            throw new ProviderValidationException("Content is required");
        }
        
        // Delegate to channel-specific validation
        validateChannelSpecificRequest(request);
    }
    
    /**
     * Simulate processing time based on provider configuration
     * 
     * @return processing time in milliseconds
     */
    protected int simulateProcessingTime() {
        int minTime = config.getMinProcessingTime();
        int maxTime = config.getMaxProcessingTime();
        return minTime + random.nextInt(maxTime - minTime);
    }
    
    /**
     * Generate external message ID for the provider
     * 
     * @return external message ID
     */
    protected String generateExternalMessageId() {
        String prefix = getProviderPrefix();
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
    
    /**
     * Handle processing interruption
     * 
     * @param processingTime processing time before interruption
     * @return failure result
     */
    protected NotificationSendResult handleInterruption(int processingTime) {
        return NotificationSendResult.failure(
            "PROCESSING_INTERRUPTED", 
            getSupportedChannel() + " processing interrupted", 
            processingTime
        );
    }
    
    /**
     * Handle general errors
     * 
     * @param throwable error that occurred
     * @param processingTime processing time before error
     * @return failure result
     */
    protected NotificationSendResult handleError(Throwable throwable, int processingTime) {
        if (throwable instanceof ProviderValidationException) {
            return NotificationSendResult.failure(
                "VALIDATION_ERROR", 
                throwable.getMessage(), 
                processingTime
            );
        }
        
        return NotificationSendResult.failure(
            "PROVIDER_ERROR", 
            "Unexpected error in " + getProviderName() + ": " + throwable.getMessage(), 
            processingTime
        );
    }
    
    /**
     * Log the result of notification sending
     * 
     * @param request original request
     * @param result send result
     */
    protected void logResult(NotificationSendRequest request, NotificationSendResult result) {
        if (result.success()) {
            logger.info("{} sent successfully to: {} with message ID: {} in {}ms", 
                getSupportedChannel(), getRecipientIdentifier(request), 
                result.externalMessageId(), result.processingTimeMs());
        } else {
            logger.warn("{} sending failed to: {} with error: {} - {} in {}ms", 
                getSupportedChannel(), getRecipientIdentifier(request), 
                result.errorCode(), result.errorMessage(), result.processingTimeMs());
        }
    }
    
    /**
     * Get recipient identifier for logging
     * 
     * @param request notification request
     * @return recipient identifier
     */
    protected abstract String getRecipientIdentifier(NotificationSendRequest request);
    
    /**
     * Validate channel-specific request requirements
     * 
     * @param request notification send request
     * @throws ProviderValidationException if channel-specific validation fails
     */
    protected abstract void validateChannelSpecificRequest(NotificationSendRequest request);
    
    /**
     * Perform the actual notification sending
     * 
     * @param request notification send request
     * @param processingTime simulated processing time
     * @return send result
     */
    protected abstract NotificationSendResult doSendNotification(NotificationSendRequest request, int processingTime);
    
    /**
     * Get provider-specific prefix for external message IDs
     * 
     * @return provider prefix
     */
    protected abstract String getProviderPrefix();
    
    /**
     * Get health check success rate for this provider
     * 
     * @return success rate between 0.0 and 1.0
     */
    protected abstract double getHealthCheckSuccessRate();
    
    /**
     * Get provider configuration
     * 
     * @return provider configuration
     */
    protected NotificationProviderConfig getConfig() {
        return config;
    }
}