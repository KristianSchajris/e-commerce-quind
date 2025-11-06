package com.ecommerce.order.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Order Response DTO
 * 
 * Data Transfer Object for order responses.
 * Contains complete order information for API responses.
 * 
 * Design Patterns Applied:
 * - DTO Pattern: Transfers data between application and web layers
 * - Builder Pattern: Fluent API for response construction
 * 
 * Web Layer:
 * - Part of REST API contract
 * - Handles HTTP response serialization
 * - Provides structured order data
 */
public class OrderResponse {
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("customerId")
    private Long customerId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("items")
    private List<OrderItemResponse> items;
    
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    @JsonProperty("currency")
    private String currency;
    
    @JsonProperty("shippingAddress")
    private AddressResponse shippingAddress;
    
    @JsonProperty("createdAt")
    private Instant createdAt;
    
    @JsonProperty("lastModifiedAt")
    private Instant lastModifiedAt;
    
    @JsonProperty("version")
    private Integer version;
    
    /**
     * Default constructor for JSON serialization
     */
    public OrderResponse() {
    }
    
    /**
     * Constructor with all fields
     */
    public OrderResponse(Long orderId, Long customerId, String status, List<OrderItemResponse> items,
                        BigDecimal totalAmount, String currency, AddressResponse shippingAddress,
                        Instant createdAt, Instant lastModifiedAt, Integer version) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.status = status;
        this.items = items;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.lastModifiedAt = lastModifiedAt;
        this.version = version;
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
    
    public List<OrderItemResponse> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItemResponse> items) {
        this.items = items;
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
    
    public AddressResponse getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(AddressResponse shippingAddress) {
        this.shippingAddress = shippingAddress;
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
     * Order Item Response DTO
     */
    public static class OrderItemResponse {
        
        @JsonProperty("productId")
        private Long productId;
        
        @JsonProperty("productName")
        private String productName;
        
        @JsonProperty("quantity")
        private Integer quantity;
        
        @JsonProperty("unitPrice")
        private BigDecimal unitPrice;
        
        @JsonProperty("totalPrice")
        private BigDecimal totalPrice;
        
        @JsonProperty("currency")
        private String currency;
        
        /**
         * Default constructor for JSON serialization
         */
        public OrderItemResponse() {
        }
        
        /**
         * Constructor with all fields
         */
        public OrderItemResponse(Long productId, String productName, Integer quantity,
                               BigDecimal unitPrice, BigDecimal totalPrice, String currency) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalPrice = totalPrice;
            this.currency = currency;
        }
        
        // Getters and Setters
        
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
        
        public BigDecimal getTotalPrice() {
            return totalPrice;
        }
        
        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
    
    /**
     * Address Response DTO
     */
    public static class AddressResponse {
        
        @JsonProperty("street")
        private String street;
        
        @JsonProperty("city")
        private String city;
        
        @JsonProperty("state")
        private String state;
        
        @JsonProperty("postalCode")
        private String postalCode;
        
        @JsonProperty("country")
        private String country;
        
        /**
         * Default constructor for JSON serialization
         */
        public AddressResponse() {
        }
        
        /**
         * Constructor with all fields
         */
        public AddressResponse(String street, String city, String state, String postalCode, String country) {
            this.street = street;
            this.city = city;
            this.state = state;
            this.postalCode = postalCode;
            this.country = country;
        }
        
        // Getters and Setters
        
        public String getStreet() {
            return street;
        }
        
        public void setStreet(String street) {
            this.street = street;
        }
        
        public String getCity() {
            return city;
        }
        
        public void setCity(String city) {
            this.city = city;
        }
        
        public String getState() {
            return state;
        }
        
        public void setState(String state) {
            this.state = state;
        }
        
        public String getPostalCode() {
            return postalCode;
        }
        
        public void setPostalCode(String postalCode) {
            this.postalCode = postalCode;
        }
        
        public String getCountry() {
            return country;
        }
        
        public void setCountry(String country) {
            this.country = country;
        }
    }
}