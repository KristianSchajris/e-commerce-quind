package com.ecommerce.payment.domain.service.base;

import com.ecommerce.payment.domain.aggregate.Payment;
import reactor.core.publisher.Mono;

/**
 * Payment Processor Interface
 * 
 * Defines the contract for payment processing operations.
 * This interface abstracts payment processing logic to allow multiple implementations
 * and facilitate testing through mocking.
 * 
 * Domain Layer:
 * - Defines payment processing contracts
 * - Enables multiple payment processor implementations
 * - Facilitates testing and dependency injection
 * - Maintains separation of concerns
 * 
 * Design Patterns:
 * - Strategy Pattern: Different implementations for different processing strategies
 * - Template Method Pattern: Common processing flow with customizable steps
 * - Factory Pattern: Can be used with implementations for different payment methods
 */
public interface PaymentProcessor {
    
    /**
     * Process payment asynchronously
     * 
     * @param payment payment to process
     * @param correlationId correlation ID for tracing and auditing
     * @return processing result wrapped in Mono
     */
    Mono<PaymentProcessingResult> processPayment(Payment payment, String correlationId);
    
    /**
     * Configure the success rate for payment processing simulation
     * 
     * @param successRate success rate between 0.0 and 1.0
     * @throws IllegalArgumentException if success rate is not between 0.0 and 1.0
     */
    void configureSuccessRate(double successRate);
    
    /**
     * Get current success rate configuration
     * 
     * @return current success rate
     */
    double getSuccessRate();
    
    /**
     * Configure processing time range for simulation
     * 
     * @param minTimeMs minimum processing time in milliseconds
     * @param maxTimeMs maximum processing time in milliseconds
     * @throws IllegalArgumentException if min > max or values are negative
     */
    void configureProcessingTimeRange(int minTimeMs, int maxTimeMs);
    
    /**
     * Get minimum processing time
     * 
     * @return minimum processing time in milliseconds
     */
    int getMinProcessingTime();
    
    /**
     * Get maximum processing time
     * 
     * @return maximum processing time in milliseconds
     */
    int getMaxProcessingTime();
    
    /**
     * Check if the processor supports retry for the given error
     * 
     * @param throwable error that occurred during processing
     * @return true if the error is retryable
     */
    boolean isRetryableError(Throwable throwable);
    
    /**
     * Get processor name for logging and identification
     * 
     * @return processor name
     */
    default String getProcessorName() {
        return getClass().getSimpleName();
    }
    
    /**
     * Check if processor is healthy and ready to process payments
     * 
     * @return true if processor is healthy
     */
    default boolean isHealthy() {
        return true;
    }
    
    /**
     * Payment Processing Result
     * 
     * Encapsulates the result of payment processing including success status,
     * transaction details, error information, and processing metrics.
     */
    class PaymentProcessingResult {
        private final boolean success;
        private final String transactionId;
        private final String errorCode;
        private final String errorMessage;
        private final int processingTimeMs;
        private final long timestamp;
        
        private PaymentProcessingResult(boolean success, String transactionId, String errorCode, 
                                      String errorMessage, int processingTimeMs) {
            this.success = success;
            this.transactionId = transactionId;
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
            this.processingTimeMs = processingTimeMs;
            this.timestamp = System.currentTimeMillis();
        }
        
        /**
         * Create successful processing result
         * 
         * @param transactionId gateway transaction ID
         * @param processingTimeMs processing time in milliseconds
         * @return successful result
         */
        public static PaymentProcessingResult success(String transactionId, int processingTimeMs) {
            return new PaymentProcessingResult(true, transactionId, null, null, processingTimeMs);
        }
        
        /**
         * Create failed processing result
         * 
         * @param errorCode error code
         * @param errorMessage error message
         * @param processingTimeMs processing time in milliseconds
         * @return failed result
         */
        public static PaymentProcessingResult failure(String errorCode, String errorMessage, int processingTimeMs) {
            return new PaymentProcessingResult(false, null, errorCode, errorMessage, processingTimeMs);
        }
        
        /**
         * Check if processing was successful
         * 
         * @return true if successful
         */
        public boolean isSuccess() { 
            return success; 
        }
        
        /**
         * Get gateway transaction ID (only available for successful processing)
         * 
         * @return transaction ID or null if failed
         */
        public String getTransactionId() { 
            return transactionId; 
        }
        
        /**
         * Get error code (only available for failed processing)
         * 
         * @return error code or null if successful
         */
        public String getErrorCode() { 
            return errorCode; 
        }
        
        /**
         * Get error message (only available for failed processing)
         * 
         * @return error message or null if successful
         */
        public String getErrorMessage() { 
            return errorMessage; 
        }
        
        /**
         * Get processing time in milliseconds
         * 
         * @return processing time
         */
        public int getProcessingTimeMs() { 
            return processingTimeMs; 
        }
        
        /**
         * Get timestamp when result was created
         * 
         * @return timestamp in milliseconds
         */
        public long getTimestamp() { 
            return timestamp; 
        }
        
        @Override
        public String toString() {
            return "PaymentProcessingResult{" +
                    "success=" + success +
                    ", transactionId='" + transactionId + '\'' +
                    ", errorCode='" + errorCode + '\'' +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", processingTimeMs=" + processingTimeMs +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }
}