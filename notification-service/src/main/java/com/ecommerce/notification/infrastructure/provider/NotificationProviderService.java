package com.ecommerce.notification.infrastructure.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Notification Provider Service
 * 
 * Service that manages and coordinates multiple notification providers.
 * Routes notifications to appropriate providers based on channel.
 * 
 * Infrastructure Layer:
 * - Provider coordination
 * - Channel routing
 * - Provider management
 */
@Service
public class NotificationProviderService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationProviderService.class);
    
    private final Map<String, NotificationProvider> providers;
    
    /**
     * Constructor with dependency injection
     * 
     * @param providerList list of available notification providers
     */
    public NotificationProviderService(List<NotificationProvider> providerList) {
        this.providers = providerList.stream()
            .collect(Collectors.toMap(
                NotificationProvider::getSupportedChannel,
                Function.identity()
            ));
        
        logger.info("Initialized notification provider service with {} providers: {}", 
            providers.size(), providers.keySet());
    }
    
    /**
     * Send notification via appropriate provider
     * 
     * @param channel delivery channel
     * @param request notification send request
     * @return send result
     */
    public Mono<NotificationProvider.NotificationSendResult> sendNotification(
            String channel, NotificationProvider.NotificationSendRequest request) {
        
        logger.debug("Sending notification via channel: {} for notification: {}", 
            channel, request.notificationId());
        
        Optional<NotificationProvider> provider = getProvider(channel);
        
        if (provider.isPresent()) {
            return provider.get().sendNotification(request)
                .doOnSuccess(result -> logger.debug("Notification sent via channel: {} with result: {}", 
                    channel, result.success() ? "SUCCESS" : "FAILURE"))
                .doOnError(error -> logger.error("Failed to send notification via channel: {}", channel, error));
        } else {
            return Mono.just(NotificationProvider.NotificationSendResult.failure(
                "UNSUPPORTED_CHANNEL", 
                "No provider available for channel: " + channel, 
                0
            ));
        }
    }
    
    /**
     * Check health of specific provider
     * 
     * @param channel delivery channel
     * @return health status
     */
    public Mono<Boolean> isProviderHealthy(String channel) {
        Optional<NotificationProvider> provider = getProvider(channel);
        
        if (provider.isPresent()) {
            return provider.get().isHealthy()
                .doOnSuccess(healthy -> logger.debug("Provider health check for channel {}: {}", 
                    channel, healthy ? "HEALTHY" : "UNHEALTHY"))
                .onErrorReturn(false);
        } else {
            return Mono.just(false);
        }
    }
    
    /**
     * Check health of all providers
     * 
     * @return map of channel to health status
     */
    public Mono<Map<String, Boolean>> checkAllProvidersHealth() {
        logger.debug("Checking health of all providers");
        
        return Mono.fromCallable(() -> 
            providers.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> {
                        try {
                            return entry.getValue().isHealthy().block();
                        } catch (Exception e) {
                            logger.warn("Health check failed for provider: {}", entry.getKey(), e);
                            return false;
                        }
                    }
                ))
        )
        .doOnSuccess(healthMap -> logger.info("Provider health check completed: {}", healthMap))
        .doOnError(error -> logger.error("Failed to check provider health", error));
    }
    
    /**
     * Get available channels
     * 
     * @return list of supported channels
     */
    public List<String> getAvailableChannels() {
        return List.copyOf(providers.keySet());
    }
    
    /**
     * Get provider for channel
     * 
     * @param channel delivery channel
     * @return provider if available
     */
    public Optional<NotificationProvider> getProvider(String channel) {
        return Optional.ofNullable(providers.get(channel.toUpperCase()));
    }
    
    /**
     * Get provider name for channel
     * 
     * @param channel delivery channel
     * @return provider name if available
     */
    public String getProviderName(String channel) {
        return getProvider(channel)
            .map(NotificationProvider::getProviderName)
            .orElse("UNKNOWN");
    }
    
    /**
     * Check if channel is supported
     * 
     * @param channel delivery channel
     * @return true if supported
     */
    public boolean isChannelSupported(String channel) {
        return providers.containsKey(channel.toUpperCase());
    }
}