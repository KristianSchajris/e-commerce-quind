package com.ecommerce.payment.domain.service;

import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import com.ecommerce.payment.infrastructure.logging.LoggingConstants;
import com.ecommerce.payment.infrastructure.logging.StructuredLogger;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Random;
import java.util.UUID;

/**
 * Payment Processor Domain Service
 * 
 * Domain service that handles payment processing logic.
 * Simulates payment gateway interactions with configurable success rates.
 * 
 * Design Patterns Applied:
 * - Domain Service Pattern: Encapsulates domain logic that doesn't belong to entities
 * - Strategy Pattern: Different processing strategies per payment method
 * - Circuit Breaker Pattern: Handles gateway failures gracefully
 * 
 * Domain Layer:
 * - Contains business logic for payment processing
 * - Simulates real payment gateway behavior
 * - Implements retry and error handling strategies
 */
@Service
public class PaymentProcessor {
    
    private final StructuredLogger logger = new StructuredLogger(PaymentProcessor.class);
    
    private static final double DEFAULT_SUCCESS_RATE = 0.85; // 85% success rate
    private static final int MIN_PROCESSING_TIME_MS = 500;
    private static final int MAX_PROCESSING_TIME_MS = 3000;
    
    private final Random random = new Random();
    private final double successRate;
    
    /**
     * Constructor with default success rate
     */
    public PaymentProcessor() {
        this.successRate = DEFAULT_SUCCESS_RATE;
    }
    
    /**
     * Constructor with configurable success rate
     * 
     * @param successRate success rate between 0.0 and 1.0
     */
    public PaymentProcessor(double successRate) {
        if (successRate < 0.0 || successRate > 1.0) {
            throw new IllegalArgumentException("Success rate must be between 0.0 and 1.0");
        }
        this.successRate = successRate;
    }
    
    /**
     * Process payment asynchronously
     * 
     * @param payment payment to process
     * @param correlationId correlation ID for tracing
     * @return processing result
     */
    public Mono<PaymentProcessingResult> processPayment(Payment payment, String correlationId) {
        long startTime = System.currentTimeMillis();
        
        // Set correlation context
        logger.setCorrelationContext(correlationId, null, null);
        logger.setBusinessContext(payment.getOrderId().toString(), payment.getPaymentId().toString());
        
        logger.logPaymentEvent(
            LoggingConstants.PROCESS_PAYMENT,
            LoggingConstants.IN_PROGRESS,
            payment.getPaymentId().toString(),
            payment.getAmount().amount(),
            payment.getPaymentMethod().name(),
            "Starting payment processing for order: {} with method: {}",
            payment.getOrderId().value(),
            payment.getPaymentMethod().name()
        );
        
        return Mono.fromCallable(() -> {
                // Start processing
                String gatewayTransactionId = generateGatewayTransactionId();
                payment.processPayment(gatewayTransactionId, correlationId, null);
                
                logger.logTechnicalEvent(
                    "GENERATE_TRANSACTION_ID",
                    LoggingConstants.SUCCESS,
                    System.currentTimeMillis() - startTime,
                    "Generated gateway transaction ID: {} for payment: {}",
                    gatewayTransactionId,
                    payment.getPaymentId().toString()
                );
                
                return gatewayTransactionId;
            })
            .flatMap(transactionId -> simulateGatewayProcessing(payment, transactionId, correlationId))
            .retryWhen(Retry.backoff(2, Duration.ofSeconds(1))
                .filter(this::isRetryableError)
                .doBeforeRetry(retrySignal -> {
                    logger.logTechnicalEvent(
                        LoggingConstants.PROCESS_PAYMENT,
                        "RETRY",
                        System.currentTimeMillis() - startTime,
                        "Retrying payment processing for payment: {} (attempt: {})",
                        payment.getPaymentId().toString(),
                        retrySignal.totalRetries() + 1
                    );
                }))
            .doOnSuccess(result -> {
                long totalDuration = System.currentTimeMillis() - startTime;
                
                logger.logPaymentEvent(
                    LoggingConstants.PROCESS_PAYMENT,
                    result.isSuccess() ? LoggingConstants.SUCCESS : LoggingConstants.FAILURE,
                    payment.getPaymentId().toString(),
                    payment.getAmount().amount(),
                    payment.getPaymentMethod().name(),
                    "Payment processing completed with result: {} in {}ms",
                    result.isSuccess() ? "SUCCESS" : "FAILURE",
                    totalDuration
                );
                
                logger.logPerformanceEvent(
                    LoggingConstants.PROCESS_PAYMENT,
                    totalDuration,
                    "Payment processing performance for method: {} amount: {}",
                    payment.getPaymentMethod().name(),
                    payment.getAmount().amount()
                );
            })
            .doOnError(error -> {
                //long totalDuration = System.currentTimeMillis() - startTime;
                
                logger.logError(
                    LoggingConstants.PROCESS_PAYMENT,
                    error.getClass().getSimpleName(),
                    error.getMessage(),
                    error
                );
            })
            .doFinally(signalType -> {
                logger.clearContext();
            });
    }
    
    /**
     * Simulate payment gateway processing
     * 
     * @param payment payment being processed
     * @param transactionId gateway transaction ID
     * @param correlationId correlation ID
     * @return processing result
     */
    private Mono<PaymentProcessingResult> simulateGatewayProcessing(
            Payment payment, String transactionId, String correlationId) {
        
        return Mono.fromCallable(() -> {
            long gatewayStartTime = System.currentTimeMillis();
            
            // Simulate processing time based on payment method
            int processingTime = calculateProcessingTime(payment.getPaymentMethod());
            
            logger.logExternalPaymentCall(
                LoggingConstants.EXTERNAL_PAYMENT_CALL,
                "SIMULATED_GATEWAY",
                transactionId,
                0,
                LoggingConstants.IN_PROGRESS,
                "Starting external payment gateway call for payment: {} with transaction: {}",
                payment.getPaymentId().toString(),
                transactionId
            );
            
            try {
                Thread.sleep(processingTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new PaymentProcessingException("Processing interrupted", "PROCESSING_INTERRUPTED");
            }
            
            // Simulate success/failure based on configured rate and payment method
            boolean isSuccess = determineProcessingOutcome(payment);
            long gatewayDuration = System.currentTimeMillis() - gatewayStartTime;
            
            if (isSuccess) {
                payment.completePayment(transactionId, correlationId, null);
                
                logger.logExternalPaymentCall(
                    LoggingConstants.EXTERNAL_PAYMENT_CALL,
                    "SIMULATED_GATEWAY",
                    transactionId,
                    gatewayDuration,
                    LoggingConstants.SUCCESS,
                    "Payment gateway call successful for payment: {} in {}ms",
                    payment.getPaymentId().toString(),
                    gatewayDuration
                );
                
                return PaymentProcessingResult.success(transactionId, processingTime);
            } else {
                PaymentError error = generatePaymentError(payment.getPaymentMethod());
                payment.failPayment(error.getErrorCode(), error.getErrorMessage(), correlationId, null);
                
                logger.logExternalPaymentCall(
                    LoggingConstants.EXTERNAL_PAYMENT_CALL,
                    "SIMULATED_GATEWAY",
                    transactionId,
                    gatewayDuration,
                    LoggingConstants.FAILURE,
                    "Payment gateway call failed for payment: {} with error: {} in {}ms",
                    payment.getPaymentId().toString(),
                    error.getErrorCode(),
                    gatewayDuration
                );
                
                // Check if this looks like fraud
                if (shouldCheckForFraud(payment, error)) {
                    logger.logFraudEvent(
                        payment.getPaymentId().toString(),
                        "MEDIUM",
                        error.getErrorCode(),
                        "Potential fraud detected: multiple failures for payment method: {} with error: {}",
                        payment.getPaymentMethod().name(),
                        error.getErrorCode()
                    );
                }
                
                return PaymentProcessingResult.failure(error.getErrorCode(), error.getErrorMessage(), processingTime);
            }
        });
    }
    
    /**
     * Calculate processing time based on payment method
     * 
     * @param paymentMethod payment method
     * @return processing time in milliseconds
     */
    private int calculateProcessingTime(PaymentMethod paymentMethod) {
        int baseTime = paymentMethod.getTypicalProcessingTimeMinutes() * 1000; // Convert to milliseconds
        
        // For simulation, use shorter times
        int minTime = Math.min(MIN_PROCESSING_TIME_MS, baseTime);
        int maxTime = Math.min(MAX_PROCESSING_TIME_MS, baseTime * 2);
        
        return minTime + random.nextInt(maxTime - minTime + 1);
    }
    
    /**
     * Determine processing outcome based on success rate and payment method
     * 
     * @param payment payment being processed
     * @return true if processing should succeed
     */
    private boolean determineProcessingOutcome(Payment payment) {
        double methodSuccessRate = getMethodSuccessRate(payment.getPaymentMethod());
        double attemptPenalty = getAttemptPenalty(payment.getAttemptCount());
        double amountFactor = getAmountFactor(payment.getAmount());
        
        double finalSuccessRate = methodSuccessRate * attemptPenalty * amountFactor;
        
        return random.nextDouble() < finalSuccessRate;
    }
    
    /**
     * Get success rate modifier for payment method
     * 
     * @param paymentMethod payment method
     * @return success rate modifier
     */
    private double getMethodSuccessRate(PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CREDIT_CARD -> successRate * 0.95; // Slightly lower due to card issues
            case DEBIT_CARD -> successRate * 0.98; // Higher success rate
            case DIGITAL_WALLET -> successRate * 0.99; // Highest success rate
            case BANK_TRANSFER -> successRate * 0.90; // Lower due to bank processing
        };
    }
    
    /**
     * Get penalty factor for retry attempts
     * 
     * @param attemptCount number of attempts
     * @return penalty factor (lower means less likely to succeed)
     */
    private double getAttemptPenalty(int attemptCount) {
        return Math.max(0.5, 1.0 - (attemptCount - 1) * 0.2);
    }
    
    /**
     * Get success rate modifier based on amount
     * 
     * @param amount payment amount
     * @return amount factor
     */
    private double getAmountFactor(Money amount) {
        // Higher amounts have slightly lower success rates due to additional checks
        double amountValue = amount.amount().doubleValue();
        
        if (amountValue > 10000) {
            return 0.85; // Large amounts
        } else if (amountValue > 1000) {
            return 0.95; // Medium amounts
        } else {
            return 1.0; // Small amounts
        }
    }
    
    /**
     * Generate payment error for failed processing
     * 
     * @param paymentMethod payment method
     * @return payment error
     */
    private PaymentError generatePaymentError(PaymentMethod paymentMethod) {
        String[] errorCodes = getErrorCodesForMethod(paymentMethod);
        String errorCode = errorCodes[random.nextInt(errorCodes.length)];
        String errorMessage = getErrorMessage(errorCode);
        
        return new PaymentError(errorCode, errorMessage);
    }
    
    /**
     * Get possible error codes for payment method
     * 
     * @param paymentMethod payment method
     * @return array of error codes
     */
    private String[] getErrorCodesForMethod(PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CREDIT_CARD -> new String[]{"CARD_DECLINED", "INSUFFICIENT_FUNDS", "EXPIRED_CARD", "INVALID_CVV"};
            case DEBIT_CARD -> new String[]{"INSUFFICIENT_FUNDS", "CARD_DECLINED", "DAILY_LIMIT_EXCEEDED"};
            case DIGITAL_WALLET -> new String[]{"INSUFFICIENT_BALANCE", "ACCOUNT_SUSPENDED", "VERIFICATION_REQUIRED"};
            case BANK_TRANSFER -> new String[]{"INSUFFICIENT_FUNDS", "ACCOUNT_CLOSED", "BANK_MAINTENANCE"};
        };
    }
    
    /**
     * Get error message for error code
     * 
     * @param errorCode error code
     * @return human-readable error message
     */
    private String getErrorMessage(String errorCode) {
        return switch (errorCode) {
            case "CARD_DECLINED" -> "Card was declined by the issuing bank";
            case "INSUFFICIENT_FUNDS" -> "Insufficient funds in the account";
            case "EXPIRED_CARD" -> "Card has expired";
            case "INVALID_CVV" -> "Invalid CVV code provided";
            case "DAILY_LIMIT_EXCEEDED" -> "Daily transaction limit exceeded";
            case "INSUFFICIENT_BALANCE" -> "Insufficient balance in digital wallet";
            case "ACCOUNT_SUSPENDED" -> "Account has been suspended";
            case "VERIFICATION_REQUIRED" -> "Additional verification required";
            case "ACCOUNT_CLOSED" -> "Bank account is closed";
            case "BANK_MAINTENANCE" -> "Bank system is under maintenance";
            default -> "Payment processing failed";
        };
    }
    
    /**
     * Check if error is retryable
     * 
     * @param throwable error that occurred
     * @return true if error can be retried
     */
    private boolean isRetryableError(Throwable throwable) {
        if (throwable instanceof PaymentProcessingException) {
            PaymentProcessingException ppe = (PaymentProcessingException) throwable;
            return "NETWORK_ERROR".equals(ppe.getErrorCode()) || 
                   "GATEWAY_TIMEOUT".equals(ppe.getErrorCode());
        }
        return false;
    }
    
    /**
     * Check if payment should be flagged for fraud detection
     * 
     * @param payment payment being processed
     * @param error payment error
     * @return true if fraud check should be performed
     */
    private boolean shouldCheckForFraud(Payment payment, PaymentError error) {
        // Simple fraud detection logic - flag if multiple card declines or high amounts
        return (payment.getAttemptCount() > 2 && "CARD_DECLINED".equals(error.getErrorCode())) ||
               (payment.getAmount().amount().doubleValue() > 5000 && "INSUFFICIENT_FUNDS".equals(error.getErrorCode()));
    }
    
    /**
     * Generate gateway transaction ID
     * 
     * @return unique transaction ID
     */
    private String generateGatewayTransactionId() {
        return "TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    /**
     * Payment Processing Result
     */
    public static class PaymentProcessingResult {
        private final boolean success;
        private final String transactionId;
        private final String errorCode;
        private final String errorMessage;
        private final int processingTimeMs;
        
        private PaymentProcessingResult(boolean success, String transactionId, String errorCode, 
                                      String errorMessage, int processingTimeMs) {
            this.success = success;
            this.transactionId = transactionId;
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
            this.processingTimeMs = processingTimeMs;
        }
        
        public static PaymentProcessingResult success(String transactionId, int processingTimeMs) {
            return new PaymentProcessingResult(true, transactionId, null, null, processingTimeMs);
        }
        
        public static PaymentProcessingResult failure(String errorCode, String errorMessage, int processingTimeMs) {
            return new PaymentProcessingResult(false, null, errorCode, errorMessage, processingTimeMs);
        }
        
        public boolean isSuccess() { return success; }
        public String getTransactionId() { return transactionId; }
        public String getErrorCode() { return errorCode; }
        public String getErrorMessage() { return errorMessage; }
        public int getProcessingTimeMs() { return processingTimeMs; }
    }
    
    /**
     * Payment Error
     */
    private static class PaymentError {
        private final String errorCode;
        private final String errorMessage;
        
        public PaymentError(String errorCode, String errorMessage) {
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
        }
        
        public String getErrorCode() { return errorCode; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    /**
     * Payment Processing Exception
     */
    public static class PaymentProcessingException extends RuntimeException {
        private final String errorCode;
        
        public PaymentProcessingException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }
        
        public String getErrorCode() { return errorCode; }
    }
}