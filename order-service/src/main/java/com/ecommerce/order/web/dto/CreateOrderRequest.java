package com.ecommerce.order.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Create Order Request DTO
 * 
 * Data Transfer Object for order creation requests.
 * Contains validation annotations for input validation.
 * 
 * Design Patterns Applied:
 * - DTO Pattern: Transfers data between web and application layers
 * - Validation Pattern: Input validation with Bean Validation
 * 
 * Web Layer:
 * - Part of REST API contract
 * - Handles HTTP request deserialization
 * - Validates incoming data
 */
public class CreateOrderRequest {
    
    @NotNull(message = "Customer ID is required")
    @JsonProperty("customerId")
    private Long customerId;
    
    @NotNull(message = "Items are required")
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    @JsonProperty("items")
    private List<CreateOrderItemRequest> items;
    
    @NotNull(message = "Shipping address is required")
    @Valid
    @JsonProperty("shippingAddress")
    private AddressRequest shippingAddress;
    
    @NotBlank(message = "Payment method is required")
    @Pattern(regexp = "CREDIT_CARD|DEBIT_CARD|DIGITAL_WALLET|BANK_TRANSFER", 
             message = "Payment method must be one of: CREDIT_CARD, DEBIT_CARD, DIGITAL_WALLET, BANK_TRANSFER")
    @JsonProperty("paymentMethod")
    private String paymentMethod;
    
    /**
     * Default constructor for JSON deserialization
     */
    public CreateOrderRequest() {
    }
    
    /**
     * Constructor with all fields
     */
    public CreateOrderRequest(Long customerId, List<CreateOrderItemRequest> items, 
                             AddressRequest shippingAddress, String paymentMethod) {
        this.customerId = customerId;
        this.items = items;
        this.shippingAddress = shippingAddress;
        this.paymentMethod = paymentMethod;
    }
    
    // Getters and Setters
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public List<CreateOrderItemRequest> getItems() {
        return items;
    }
    
    public void setItems(List<CreateOrderItemRequest> items) {
        this.items = items;
    }
    
    public AddressRequest getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(AddressRequest shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Create Order Item Request DTO
     */
    public static class CreateOrderItemRequest {
        
        @NotNull(message = "Product ID is required")
        @JsonProperty("productId")
        private Long productId;
        
        @NotBlank(message = "Product name is required")
        @Size(min = 1, max = 255, message = "Product name must be between 1 and 255 characters")
        @JsonProperty("productName")
        private String productName;
        
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 100, message = "Quantity cannot exceed 100")
        @JsonProperty("quantity")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Unit price must have at most 10 integer digits and 2 decimal places")
        @JsonProperty("unitPrice")
        private BigDecimal unitPrice;
        
        @NotBlank(message = "Currency is required")
        @Pattern(regexp = "USD|EUR|GBP", message = "Currency must be one of: USD, EUR, GBP")
        @JsonProperty("currency")
        private String currency;
        
        /**
         * Default constructor for JSON deserialization
         */
        public CreateOrderItemRequest() {
        }
        
        /**
         * Constructor with all fields
         */
        public CreateOrderItemRequest(Long productId, String productName, Integer quantity, 
                                    BigDecimal unitPrice, String currency) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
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
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
    
    /**
     * Address Request DTO
     */
    public static class AddressRequest {
        
        @NotBlank(message = "Street is required")
        @Size(min = 1, max = 255, message = "Street must be between 1 and 255 characters")
        @JsonProperty("street")
        private String street;
        
        @NotBlank(message = "City is required")
        @Size(min = 1, max = 100, message = "City must be between 1 and 100 characters")
        @JsonProperty("city")
        private String city;
        
        @NotBlank(message = "State is required")
        @Size(min = 1, max = 100, message = "State must be between 1 and 100 characters")
        @JsonProperty("state")
        private String state;
        
        @NotBlank(message = "Postal code is required")
        @Pattern(regexp = "\\d{5}(-\\d{4})?", message = "Postal code must be in format 12345 or 12345-6789")
        @JsonProperty("postalCode")
        private String postalCode;
        
        @NotBlank(message = "Country is required")
        @Size(min = 2, max = 3, message = "Country must be 2 or 3 characters")
        @JsonProperty("country")
        private String country;
        
        /**
         * Default constructor for JSON deserialization
         */
        public AddressRequest() {
        }
        
        /**
         * Constructor with all fields
         */
        public AddressRequest(String street, String city, String state, String postalCode, String country) {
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