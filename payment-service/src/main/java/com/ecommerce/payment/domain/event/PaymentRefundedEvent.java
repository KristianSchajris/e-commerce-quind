package com.ecommerce.payment.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event fired when a payment is refunded
 */
public class PaymentRefundedEvent extends DomainEvent {
    
    private final String paymentId;
    private final String orderId;
    private final BigDecimal refundAmount;
    private final String refundReason;
    private final String refundReference;
    
    public PaymentRefundedEvent(String paymentId, String orderId, BigDecimal refundAmount, 
                               String refundReason, String refundReference,
                               String correlationId, String userId, Long version) {
        super(paymentId, correlationId, userId, version);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.refundAmount = refundAmount;
        this.refundReason = refundReason;
        this.refundReference = refundReference;
    }
    
    // Constructor for deserialization
    public PaymentRefundedEvent(String eventId, String aggregateId, String eventType,
                               Instant occurredOn, String correlationId, String userId, Long version,
                               String paymentId, String orderId, BigDecimal refundAmount,
                               String refundReason, String refundReference) {
        super(eventId, aggregateId, eventType, occurredOn, correlationId, userId, version);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.refundAmount = refundAmount;
        this.refundReason = refundReason;
        this.refundReference = refundReference;
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public BigDecimal getRefundAmount() {
        return refundAmount;
    }
    
    public String getRefundReason() {
        return refundReason;
    }
    
    public String getRefundReference() {
        return refundReference;
    }
}