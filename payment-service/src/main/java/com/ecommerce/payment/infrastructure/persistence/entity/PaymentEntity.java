package com.ecommerce.payment.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Payment Entity for R2DBC Persistence
 * 
 * JPA/R2DBC entity representing payment data in PostgreSQL.
 * Maps between domain aggregate and database representation.
 * 
 * Design Patterns Applied:
 * - Data Mapper Pattern: Maps between domain and persistence models
 * - Entity Pattern: Represents database table structure
 * 
 * Infrastructure Layer:
 * - Part of persistence adapter implementation
 * - Framework-specific annotations for R2DBC
 */
@Table("payments")
public class PaymentEntity {
    
    @Id
    @Column("payment_id")
    private UUID paymentId;
    
    @Column("order_id")
    private UUID orderId;
    
    @Column("amount")
    private BigDecimal amount;
    
    @Column("currency")
    private String currency;
    
    @Column("payment_method")
    private String paymentMethod;
    
    @Column("status")
    private String status;
    
    @Column("created_at")
    private Instant createdAt;
    
    @Column("last_modified_at")
    private Instant lastModifiedAt;
    
    @Version
    @Column("version")
    private Integer version;
    
    /**
     * Default constructor for R2DBC
     */
    public PaymentEntity() {
    }
    
    /**
     * Constructor with all fields
     */
    public PaymentEntity(UUID paymentId, UUID orderId, BigDecimal amount, String currency,
                        String paymentMethod, String status, Instant createdAt, 
                        Instant lastModifiedAt, Integer version) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.createdAt = createdAt;
        this.lastModifiedAt = lastModifiedAt;
        this.version = version;
    }
    
    // Getters and Setters
    
    public UUID getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public Instant getLastModifiedAt() {
        return lastModifiedAt;
    }
    
    public void setLastModifiedAt(Instant lastModifiedAt) {
        this.lastModifiedAt = lastModifiedAt;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PaymentEntity that = (PaymentEntity) obj;
        return Objects.equals(paymentId, that.paymentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }
    
    @Override
    public String toString() {
        return String.format("PaymentEntity{paymentId=%s, orderId=%s, status='%s', amount=%s}",
            paymentId, orderId, status, amount);
    }
}