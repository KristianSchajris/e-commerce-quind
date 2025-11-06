package com.ecommerce.notification.infrastructure.health.base;

import java.time.Duration;
import java.util.Objects;

/**
 * Health Check Configuration
 * 
 * Configuration class for health check behavior including:
 * - Cache settings
 * - Timeout configuration
 * - Health check criteria
 * - Performance settings
 * 
 * Infrastructure Layer:
 * - Health check configuration
 * - Performance tuning
 * - Health check customization
 */
public class HealthCheckConfig {
    
    private final boolean cacheEnabled;
    private final Duration cacheDuration;
    private final Duration timeout;
    private final int retryAttempts;
    private final Duration retryDelay;
    
    /**
     * Constructor for health check configuration
     * 
     * @param cacheEnabled whether to cache health check results
     * @param cacheDuration how long to cache results
     * @param timeout timeout for health check operations
     * @param retryAttempts number of retry attempts on failure
     * @param retryDelay delay between retry attempts
     */
    public HealthCheckConfig(
            boolean cacheEnabled,
            Duration cacheDuration,
            Duration timeout,
            int retryAttempts,
            Duration retryDelay) {
        
        this.cacheEnabled = cacheEnabled;
        this.cacheDuration = Objects.requireNonNull(cacheDuration, "Cache duration cannot be null");
        this.timeout = Objects.requireNonNull(timeout, "Timeout cannot be null");
        
        if (retryAttempts < 0) {
            throw new IllegalArgumentException("Retry attempts cannot be negative");
        }
        this.retryAttempts = retryAttempts;
        
        this.retryDelay = Objects.requireNonNull(retryDelay, "Retry delay cannot be null");
    }
    
    /**
     * Create default health check configuration
     * 
     * @return default configuration
     */
    public static HealthCheckConfig defaultConfig() {
        return new HealthCheckConfig(
            true,                    // Cache enabled
            Duration.ofSeconds(30),  // Cache for 30 seconds
            Duration.ofSeconds(5),   // 5 second timeout
            2,                       // 2 retry attempts
            Duration.ofMillis(500)   // 500ms retry delay
        );
    }
    
    /**
     * Create configuration with custom cache duration
     * 
     * @param cacheDuration cache duration
     * @return configuration with custom cache duration
     */
    public static HealthCheckConfig withCacheDuration(Duration cacheDuration) {
        return new HealthCheckConfig(
            true,
            cacheDuration,
            Duration.ofSeconds(5),
            2,
            Duration.ofMillis(500)
        );
    }
    
    /**
     * Create configuration with custom timeout
     * 
     * @param timeout health check timeout
     * @return configuration with custom timeout
     */
    public static HealthCheckConfig withTimeout(Duration timeout) {
        return new HealthCheckConfig(
            true,
            Duration.ofSeconds(30),
            timeout,
            2,
            Duration.ofMillis(500)
        );
    }
    
    /**
     * Create configuration with caching disabled
     * 
     * @return configuration with caching disabled
     */
    public static HealthCheckConfig withoutCache() {
        return new HealthCheckConfig(
            false,
            Duration.ofSeconds(30),
            Duration.ofSeconds(5),
            2,
            Duration.ofMillis(500)
        );
    }
    
    /**
     * Create configuration with custom retry settings
     * 
     * @param retryAttempts number of retry attempts
     * @param retryDelay delay between retries
     * @return configuration with custom retry settings
     */
    public static HealthCheckConfig withRetry(int retryAttempts, Duration retryDelay) {
        return new HealthCheckConfig(
            true,
            Duration.ofSeconds(30),
            Duration.ofSeconds(5),
            retryAttempts,
            retryDelay
        );
    }
    
    /**
     * Check if caching is enabled
     * 
     * @return true if caching is enabled
     */
    public boolean isCacheEnabled() {
        return cacheEnabled;
    }
    
    /**
     * Get cache duration
     * 
     * @return cache duration
     */
    public Duration getCacheDuration() {
        return cacheDuration;
    }
    
    /**
     * Get health check timeout
     * 
     * @return timeout duration
     */
    public Duration getTimeout() {
        return timeout;
    }
    
    /**
     * Get number of retry attempts
     * 
     * @return retry attempts
     */
    public int getRetryAttempts() {
        return retryAttempts;
    }
    
    /**
     * Get retry delay
     * 
     * @return retry delay duration
     */
    public Duration getRetryDelay() {
        return retryDelay;
    }
    
    /**
     * Create a copy of this configuration with different cache settings
     * 
     * @param cacheEnabled whether to enable caching
     * @param cacheDuration cache duration
     * @return new configuration with updated cache settings
     */
    public HealthCheckConfig withCache(boolean cacheEnabled, Duration cacheDuration) {
        return new HealthCheckConfig(cacheEnabled, cacheDuration, timeout, retryAttempts, retryDelay);
    }
    
    /**
     * Create a copy of this configuration with different timeout
     * 
     * @param newTimeout new timeout
     * @return new configuration with updated timeout
     */
    public HealthCheckConfig withNewTimeout(Duration newTimeout) {
        return new HealthCheckConfig(cacheEnabled, cacheDuration, newTimeout, retryAttempts, retryDelay);
    }
    
    /**
     * Create a copy of this configuration with different retry settings
     * 
     * @param newRetryAttempts retry attempts
     * @param newRetryDelay retry delay
     * @return new configuration with updated retry settings
     */
    public HealthCheckConfig withNewRetry(int newRetryAttempts, Duration newRetryDelay) {
        return new HealthCheckConfig(cacheEnabled, cacheDuration, timeout, newRetryAttempts, newRetryDelay);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthCheckConfig that = (HealthCheckConfig) o;
        return cacheEnabled == that.cacheEnabled &&
               retryAttempts == that.retryAttempts &&
               Objects.equals(cacheDuration, that.cacheDuration) &&
               Objects.equals(timeout, that.timeout) &&
               Objects.equals(retryDelay, that.retryDelay);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(cacheEnabled, cacheDuration, timeout, retryAttempts, retryDelay);
    }
    
    @Override
    public String toString() {
        return "HealthCheckConfig{" +
               "cacheEnabled=" + cacheEnabled +
               ", cacheDuration=" + cacheDuration +
               ", timeout=" + timeout +
               ", retryAttempts=" + retryAttempts +
               ", retryDelay=" + retryDelay +
               '}';
    }
}