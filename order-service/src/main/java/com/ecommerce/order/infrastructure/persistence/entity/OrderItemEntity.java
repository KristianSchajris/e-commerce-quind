package com.ecommerce.order.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Order Item Entity for R2DBC Persistence
 * 
 * JPA/R2DBC entity representing order item data in PostgreSQL.
 * Maps between domain entity and database representation.
 * 
 * Design Patterns Applied:
 * - Data Mapper Pattern: Maps between domain and persistence models
 * - Entity Pattern: Represents database table structure
 * 
 * Infrastructure Layer:
 * - Part of persistence adapter implementation
 * - Framework-specific annotations for R2DBC
 */
@Table("order_items")
public class OrderItemEntity {
    
    @Id
    @Column("id")
    private Long id;
    
    @Column("order_id")
    private Long orderId;
    
    @Column("product_id")
    private Long productId;
    
    @Column("product_name")
    private String productName;
    
    @Column("quantity")
    private Integer quantity;
    
    @Column("unit_price")
    private BigDecimal unitPrice;
    
    @Column("currency")
    private String currency;
    
    /**
     * Default constructor for R2DBC
     */
    public OrderItemEntity() {
    }
    
    /**
     * Constructor with all fields
     */
    public OrderItemEntity(Long id, Long orderId, Long productId, String productName, 
                          Integer quantity, BigDecimal unitPrice, String currency) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.currency = currency;
    }
    
    /**
     * Constructor without ID (for new entities)
     */
    public OrderItemEntity(Long orderId, Long productId, String productName, 
                          Integer quantity, BigDecimal unitPrice, String currency) {
        this(null, orderId, productId, productName, quantity, unitPrice, currency);
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Calculate total price for this item
     * 
     * @return total price (unit price * quantity)
     */
    public BigDecimal getTotalPrice() {
        if (unitPrice == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OrderItemEntity that = (OrderItemEntity) obj;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("OrderItemEntity{id=%d, orderId=%s, productId=%s, productName='%s', quantity=%d, unitPrice=%s}",
            id, orderId, productId, productName, quantity, unitPrice);
    }
}