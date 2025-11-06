package com.ecommerce.payment.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when a payment is validated
 */
public class PaymentValidatedEvent extends DomainEvent {
    
    private final String paymentId;
    private final String orderId;
    private final BigDecimal amount;
    private final String validationResult;
    private final String validationDetails;
    
    public PaymentValidatedEvent(String paymentId, String orderId, BigDecimal amount,
                                String validationResult, String validationDetails,
                                String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.validationResult = validationResult;
        this.validationDetails = validationDetails;
    }
    
    // Constructor for deserialization
    public PaymentValidatedEvent(String eventId, String aggregateId, String eventType,
                                Instant occurredOn, String correlationId, String userId, Long version,
                                String paymentId, String orderId, BigDecimal amount,
                                String validationResult, String validationDetails) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.validationResult = validationResult;
        this.validationDetails = validationDetails;
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public String getValidationResult() {
        return validationResult;
    }
    
    public String getValidationDetails() {
        return validationDetails;
    }
}