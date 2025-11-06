package com.ecommerce.order.infrastructure.persistence.entity;

import org.springframework.data.annotation.Transient;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Order Entity for R2DBC Persistence
 * 
 * JPA/R2DBC entity representing order data in PostgreSQL.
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
@Table("orders")
public class OrderEntity implements Persistable<Long> {
    
    @Id
    @Column("order_id")
    private Long orderId;
    
    @Column("customer_id")
    private Long customerId;
    
    @Column("status")
    private String status;
    
    @Column("total_amount")
    private BigDecimal totalAmount;
    
    @Column("currency")
    private String currency;
    
    @Column("shipping_street")
    private String shippingStreet;
    
    @Column("shipping_city")
    private String shippingCity;
    
    @Column("shipping_state")
    private String shippingState;
    
    @Column("shipping_postal_code")
    private String shippingPostalCode;
    
    @Column("shipping_country")
    private String shippingCountry;
    
    @Column("created_at")
    private Instant createdAt;
    
    @Column("last_modified_at")
    private Instant lastModifiedAt;
    
    @Version
    @Column("version")
    private Integer version;

    @Transient
    private boolean isNew;
    
    /**
     * Default constructor for R2DBC
     */
    public OrderEntity() {
    }
    
    /**
     * Constructor with all fields
     */
    public OrderEntity(Long orderId, Long customerId, String status, BigDecimal totalAmount, 
                      String currency, String shippingStreet, String shippingCity, 
                      String shippingState, String shippingPostalCode, String shippingCountry,
                      Instant createdAt, Instant lastModifiedAt, Integer version) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.shippingStreet = shippingStreet;
        this.shippingCity = shippingCity;
        this.shippingState = shippingState;
        this.shippingPostalCode = shippingPostalCode;
        this.shippingCountry = shippingCountry;
        this.createdAt = createdAt;
        this.lastModifiedAt = lastModifiedAt;
        this.version = version;
        this.isNew = false;
    }
    
    // Getters and Setters
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getShippingStreet() {
        return shippingStreet;
    }
    
    public void setShippingStreet(String shippingStreet) {
        this.shippingStreet = shippingStreet;
    }
    
    public String getShippingCity() {
        return shippingCity;
    }
    
    public void setShippingCity(String shippingCity) {
        this.shippingCity = shippingCity;
    }
    
    public String getShippingState() {
        return shippingState;
    }
    
    public void setShippingState(String shippingState) {
        this.shippingState = shippingState;
    }
    
    public String getShippingPostalCode() {
        return shippingPostalCode;
    }
    
    public void setShippingPostalCode(String shippingPostalCode) {
        this.shippingPostalCode = shippingPostalCode;
    }
    
    public String getShippingCountry() {
        return shippingCountry;
    }
    
    public void setShippingCountry(String shippingCountry) {
        this.shippingCountry = shippingCountry;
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

    /**
     * Mark this entity as new to force INSERT even if ID is non-null.
     */
    public void markNew() {
        this.isNew = true;
    }

    /**
     * Persistable implementation: return the identifier.
     */
    @Override
    public Long getId() {
        return orderId;
    }

    /**
     * Persistable implementation: whether the entity is new.
     * We consider it new if explicitly marked or if version is null.
     */
    @Override
    public boolean isNew() {
        return isNew || version == null;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OrderEntity that = (OrderEntity) obj;
        return Objects.equals(orderId, that.orderId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }
    
    @Override
    public String toString() {
        return String.format("OrderEntity{orderId=%s, customerId=%s, status='%s', totalAmount=%s}",
            orderId, customerId, status, totalAmount);
    }
}