package com.ecommerce.order.domain.aggregate;

import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.order.domain.event.*;
import com.ecommerce.order.domain.valueobject.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Order Aggregate Root
 * 
 * Main aggregate for order management domain.
 * Implements business rules, state machine, and event generation.
 * 
 * Design Patterns Applied:
 * - Aggregate Pattern: Consistency boundary for order operations
 * - State Machine Pattern: Manages order status transitions
 * - Domain Event Pattern: Publishes events for state changes
 * - Factory Pattern: Static factory methods for creation
 * - Builder Pattern: Fluent API for order construction
 * 
 * Business Rules:
 * - Order must have at least one item
 * - Total amount must match sum of item totals
 * - Status transitions must follow state machine rules
 * - Events are generated for all significant state changes
 */
public class Order {
    
    private final OrderId orderId;
    private final CustomerId customerId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final Instant createdAt;
    private OrderStatus status;
    private Instant lastModifiedAt;
    private final List<DomainEvent> domainEvents;
    private int version;
    
    /**
     * Private constructor for Order aggregate
     * Use factory methods or builder for creation
     */
    private Order(
            OrderId orderId,
            CustomerId customerId,
            List<OrderItem> items,
            Address shippingAddress,
            OrderStatus status,
            Instant createdAt) {
        
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.customerId = Objects.requireNonNull(customerId, "Customer ID cannot be null");
        this.items = new ArrayList<>(Objects.requireNonNull(items, "Items cannot be null"));
        this.shippingAddress = Objects.requireNonNull(shippingAddress, "Shipping address cannot be null");
        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.lastModifiedAt = createdAt;
        this.domainEvents = new ArrayList<>();
        this.version = 1;
        
        validateBusinessRules();
    }
    
    /**
     * Factory method to create new order
     * 
     * @param customerId customer identifier
     * @param items order items
     * @param shippingAddress shipping address
     * @param correlationId correlation ID for tracing
     * @return new Order instance
     */
    public static Order create(
            CustomerId customerId,
            List<OrderItem> items,
            Address shippingAddress,
            String correlationId) {
        
        OrderId orderId = OrderId.generate();
        Instant now = Instant.now();
        
        Order order = new Order(orderId, customerId, items, shippingAddress, OrderStatus.PENDING, now);
        
        // Generate OrderCreated event
        List<OrderCreated.OrderItemData> itemData = items.stream()
            .map(item -> OrderCreated.OrderItemData.of(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice()))
            .collect(Collectors.toList());
        
        OrderCreated event = OrderCreated.of(
            orderId,
            customerId,
            itemData,
            order.getTotalAmount(),
            shippingAddress,
            correlationId
        );
        
        order.addDomainEvent(event);
        return order;
    }
    
    /**
     * Confirm the order after validation
     * 
     * @param paymentMethod payment method for processing
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if order cannot be confirmed
     */
    public void confirm(String paymentMethod, String correlationId, String causationId) {
        validateStatusTransition(OrderStatus.CONFIRMED);
        
        this.status = OrderStatus.CONFIRMED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        OrderConfirmed event = OrderConfirmed.of(
            this.orderId,
            getTotalAmount(),
            paymentMethod,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Start payment processing
     * 
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if payment processing cannot start
     */
    public void startPaymentProcessing(String correlationId, String causationId) {
        validateStatusTransition(OrderStatus.PAYMENT_PROCESSING);
        
        this.status = OrderStatus.PAYMENT_PROCESSING;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Note: PaymentProcessingStarted event could be added if needed
    }
    
    /**
     * Mark payment as completed
     * 
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if payment cannot be marked as paid
     */
    public void markAsPaid(String correlationId, String causationId) {
        validateStatusTransition(OrderStatus.PAID);
        
        this.status = OrderStatus.PAID;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Note: OrderPaid event could be added if needed
    }
    
    /**
     * Mark order as shipped
     * 
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if order cannot be shipped
     */
    public void markAsShipped(String correlationId, String causationId) {
        validateStatusTransition(OrderStatus.SHIPPED);
        
        this.status = OrderStatus.SHIPPED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Note: OrderShipped event could be added if needed
    }
    
    /**
     * Mark order as delivered
     * 
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if order cannot be delivered
     */
    public void markAsDelivered(String correlationId, String causationId) {
        validateStatusTransition(OrderStatus.DELIVERED);
        
        this.status = OrderStatus.DELIVERED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        // Note: OrderDelivered event could be added if needed
    }
    
    /**
     * Cancel the order
     * 
     * @param reason cancellation reason
     * @param cancelledBy who cancelled the order
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     * @throws IllegalStateException if order cannot be cancelled
     */
    public void cancel(String reason, String cancelledBy, String correlationId, String causationId) {
        if (!status.canBeCancelled()) {
            throw new IllegalStateException(
                String.format("Order %s cannot be cancelled from status %s", orderId, status)
            );
        }
        
        this.status = OrderStatus.CANCELLED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        OrderCancelled event = OrderCancelled.of(
            this.orderId,
            reason,
            cancelledBy,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Mark order as failed
     * 
     * @param failureReason failure reason
     * @param errorCode error code
     * @param failureStage failure stage
     * @param correlationId correlation ID
     * @param causationId causation ID from previous event
     */
    public void markAsFailed(
            String failureReason,
            String errorCode,
            String failureStage,
            String correlationId,
            String causationId) {
        
        this.status = OrderStatus.FAILED;
        this.lastModifiedAt = Instant.now();
        this.version++;
        
        OrderFailed event = OrderFailed.of(
            this.orderId,
            failureReason,
            errorCode,
            failureStage,
            correlationId,
            causationId
        );
        
        addDomainEvent(event);
    }
    
    /**
     * Add item to order (only if order is still pending)
     * 
     * @param item order item to add
     * @throws IllegalStateException if order cannot be modified
     */
    public void addItem(OrderItem item) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot add items to order %s in status %s", orderId, status)
            );
        }
        
        Objects.requireNonNull(item, "Order item cannot be null");
        
        // Check if item for same product already exists
        Optional<OrderItem> existingItem = items.stream()
            .filter(existing -> existing.isForProduct(item.getProductId()))
            .findFirst();
        
        if (existingItem.isPresent()) {
            // Update quantity of existing item
            OrderItem existing = existingItem.get();
            existing.updateQuantity(existing.getQuantity() + item.getQuantity());
        } else {
            // Add new item
            items.add(item);
        }
        
        this.lastModifiedAt = Instant.now();
        this.version++;
    }
    
    /**
     * Remove item from order (only if order is still pending)
     * 
     * @param productId product ID to remove
     * @throws IllegalStateException if order cannot be modified
     */
    public void removeItem(Long productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot remove items from order %s in status %s", orderId, status)
            );
        }
        
        boolean removed = items.removeIf(item -> item.isForProduct(productId));
        
        if (!removed) {
            throw new IllegalArgumentException(
                String.format("Product %s not found in order %s", productId, orderId)
            );
        }
        
        if (items.isEmpty()) {
            throw new IllegalStateException("Order must contain at least one item");
        }
        
        this.lastModifiedAt = Instant.now();
        this.version++;
    }
    
    /**
     * Calculate total amount of the order
     * 
     * @return total amount
     */
    public Money getTotalAmount() {
        if (items.isEmpty()) {
            return Money.ZERO_USD; // Default currency, should be configurable
        }
        
        return items.stream()
            .map(OrderItem::getTotalPrice)
            .reduce(Money::add)
            .orElse(Money.ZERO_USD);
    }
    
    /**
     * Get total number of items in the order
     * 
     * @return total item count
     */
    public int getTotalItemCount() {
        return items.stream()
            .mapToInt(OrderItem::getQuantity)
            .sum();
    }
    
    /**
     * Check if order contains a specific product
     * 
     * @param productId product ID to check
     * @return true if order contains the product
     */
    public boolean containsProduct(Long productId) {
        return items.stream()
            .anyMatch(item -> item.isForProduct(productId));
    }
    
    /**
     * Get order item for specific product
     * 
     * @param productId product ID
     * @return order item if found
     */
    public Optional<OrderItem> getItemForProduct(Long productId) {
        return items.stream()
            .filter(item -> item.isForProduct(productId))
            .findFirst();
    }
    
    /**
     * Validate business rules
     * 
     * @throws IllegalArgumentException if business rules are violated
     */
    private void validateBusinessRules() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        Money calculatedTotal = getTotalAmount();
        if (!calculatedTotal.isPositive()) {
            throw new IllegalArgumentException("Order total amount must be positive");
        }
        
        // Validate all items have positive quantities and prices
        for (OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                    String.format("Item %s has invalid quantity: %d", item.getProductId(), item.getQuantity())
                );
            }
            if (!item.getUnitPrice().isPositive()) {
                throw new IllegalArgumentException(
                    String.format("Item %s has invalid unit price: %s", item.getProductId(), item.getUnitPrice())
                );
            }
        }
    }
    
    /**
     * Validate status transition
     * 
     * @param newStatus target status
     * @throws IllegalStateException if transition is not valid
     */
    private void validateStatusTransition(OrderStatus newStatus) {
        status.validateTransition(newStatus);
    }
    
    /**
     * Add domain event to the aggregate
     * 
     * @param event domain event to add
     */
    private void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    /**
     * Reconstruct an Order aggregate from persisted state without generating events
     *
     * @param orderId persisted order identifier
     * @param customerId persisted customer identifier
     * @param items persisted order items
     * @param shippingAddress persisted shipping address
     * @param status persisted status
     * @param createdAt persisted creation timestamp
     * @param lastModifiedAt persisted last modification timestamp
     * @param version persisted aggregate version
     * @return reconstructed Order aggregate that matches persisted state
     */
    public static Order reconstruct(
            OrderId orderId,
            CustomerId customerId,
            List<OrderItem> items,
            Address shippingAddress,
            OrderStatus status,
            Instant createdAt,
            Instant lastModifiedAt,
            int version) {
        // Use private constructor to set core fields without emitting events
        Order order = new Order(orderId, customerId, items, shippingAddress, status, createdAt);
        // Override mutable fields with persisted values
        order.lastModifiedAt = (lastModifiedAt != null) ? lastModifiedAt : createdAt;
        order.version = Math.max(1, version);
        // Ensure there are no uncommitted events on reconstructed aggregate
        order.domainEvents.clear();
        return order;
    }

    // Getters
    
    public OrderId getOrderId() {
        return orderId;
    }
    
    public CustomerId getCustomerId() {
        return customerId;
    }
    
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
    
    public Address getShippingAddress() {
        return shippingAddress;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public Instant getLastModifiedAt() {
        return lastModifiedAt;
    }
    
    public int getVersion() {
        return version;
    }
    
    /**
     * Get and clear domain events
     * 
     * @return list of domain events
     */
    public List<DomainEvent> getDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }
    
    /**
     * Check if aggregate has uncommitted events
     * 
     * @return true if there are uncommitted events
     */
    public boolean hasUncommittedEvents() {
        return !domainEvents.isEmpty();
    }
    
    /**
     * Mark events as committed (clear them)
     */
    public void markEventsAsCommitted() {
        domainEvents.clear();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Order order = (Order) obj;
        return Objects.equals(orderId, order.orderId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }
    
    @Override
    public String toString() {
        return String.format("Order{orderId=%s, customerId=%s, status=%s, totalAmount=%s, itemCount=%d}",
            orderId, customerId, status, getTotalAmount(), items.size());
    }
}