package com.ecommerce.notification.infrastructure.provider.base;

import java.util.Map;
import java.util.Objects;

/**
 * Notification Provider Configuration
 * 
 * Configuration class for notification providers containing:
 * - Provider identification
 * - Performance settings
 * - Success rate configuration
 * - Provider-specific settings
 * 
 * Infrastructure Layer:
 * - Provider configuration
 * - Performance tuning
 * - Provider customization
 */
public class NotificationProviderConfig {
    
    private final String providerName;
    private final String channel;
    private final double successRate;
    private final int minProcessingTime;
    private final int maxProcessingTime;
    private final Map<String, Object> providerSpecificConfig;
    
    /**
     * Constructor for notification provider configuration
     * 
     * @param providerName name of the provider
     * @param channel supported channel
     * @param successRate success rate between 0.0 and 1.0
     * @param minProcessingTime minimum processing time in milliseconds
     * @param maxProcessingTime maximum processing time in milliseconds
     * @param providerSpecificConfig provider-specific configuration
     */
    public NotificationProviderConfig(
            String providerName,
            String channel,
            double successRate,
            int minProcessingTime,
            int maxProcessingTime,
            Map<String, Object> providerSpecificConfig) {
        
        this.providerName = Objects.requireNonNull(providerName, "Provider name cannot be null");
        this.channel = Objects.requireNonNull(channel, "Channel cannot be null");
        
        if (successRate < 0.0 || successRate > 1.0) {
            throw new IllegalArgumentException("Success rate must be between 0.0 and 1.0");
        }
        this.successRate = successRate;
        
        if (minProcessingTime < 0) {
            throw new IllegalArgumentException("Min processing time cannot be negative");
        }
        this.minProcessingTime = minProcessingTime;
        
        if (maxProcessingTime < minProcessingTime) {
            throw new IllegalArgumentException("Max processing time cannot be less than min processing time");
        }
        this.maxProcessingTime = maxProcessingTime;
        
        this.providerSpecificConfig = providerSpecificConfig != null ? 
            Map.copyOf(providerSpecificConfig) : Map.of();
    }
    
    /**
     * Create default configuration for a provider
     * 
     * @param providerName provider name
     * @param channel supported channel
     * @return default configuration
     */
    public static NotificationProviderConfig defaultConfig(String providerName, String channel) {
        return new NotificationProviderConfig(
            providerName,
            channel,
            0.90, // 90% success rate
            100,  // 100ms min processing time
            1000, // 1000ms max processing time
            Map.of()
        );
    }
    
    /**
     * Create configuration with custom success rate
     * 
     * @param providerName provider name
     * @param channel supported channel
     * @param successRate custom success rate
     * @return configuration with custom success rate
     */
    public static NotificationProviderConfig withSuccessRate(String providerName, String channel, double successRate) {
        return new NotificationProviderConfig(
            providerName,
            channel,
            successRate,
            100,  // 100ms min processing time
            1000, // 1000ms max processing time
            Map.of()
        );
    }
    
    /**
     * Create configuration with custom processing times
     * 
     * @param providerName provider name
     * @param channel supported channel
     * @param minProcessingTime minimum processing time
     * @param maxProcessingTime maximum processing time
     * @return configuration with custom processing times
     */
    public static NotificationProviderConfig withProcessingTimes(
            String providerName, 
            String channel, 
            int minProcessingTime, 
            int maxProcessingTime) {
        return new NotificationProviderConfig(
            providerName,
            channel,
            0.90, // 90% success rate
            minProcessingTime,
            maxProcessingTime,
            Map.of()
        );
    }
    
    /**
     * Get provider name
     * 
     * @return provider name
     */
    public String getProviderName() {
        return providerName;
    }
    
    /**
     * Get supported channel
     * 
     * @return supported channel
     */
    public String getChannel() {
        return channel;
    }
    
    /**
     * Get success rate
     * 
     * @return success rate between 0.0 and 1.0
     */
    public double getSuccessRate() {
        return successRate;
    }
    
    /**
     * Get minimum processing time
     * 
     * @return minimum processing time in milliseconds
     */
    public int getMinProcessingTime() {
        return minProcessingTime;
    }
    
    /**
     * Get maximum processing time
     * 
     * @return maximum processing time in milliseconds
     */
    public int getMaxProcessingTime() {
        return maxProcessingTime;
    }
    
    /**
     * Get provider-specific configuration
     * 
     * @return immutable map of provider-specific configuration
     */
    public Map<String, Object> getProviderSpecificConfig() {
        return providerSpecificConfig;
    }
    
    /**
     * Get provider-specific configuration value
     * 
     * @param key configuration key
     * @param defaultValue default value if key not found
     * @param <T> type of the configuration value
     * @return configuration value or default
     */
    @SuppressWarnings("unchecked")
    public <T> T getProviderSpecificConfig(String key, T defaultValue) {
        return (T) providerSpecificConfig.getOrDefault(key, defaultValue);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationProviderConfig that = (NotificationProviderConfig) o;
        return Double.compare(that.successRate, successRate) == 0 &&
               minProcessingTime == that.minProcessingTime &&
               maxProcessingTime == that.maxProcessingTime &&
               Objects.equals(providerName, that.providerName) &&
               Objects.equals(channel, that.channel) &&
               Objects.equals(providerSpecificConfig, that.providerSpecificConfig);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(providerName, channel, successRate, minProcessingTime, maxProcessingTime, providerSpecificConfig);
    }
    
    @Override
    public String toString() {
        return "NotificationProviderConfig{" +
               "providerName='" + providerName + '\'' +
               ", channel='" + channel + '\'' +
               ", successRate=" + successRate +
               ", minProcessingTime=" + minProcessingTime +
               ", maxProcessingTime=" + maxProcessingTime +
               ", providerSpecificConfig=" + providerSpecificConfig +
               '}';
    }
}