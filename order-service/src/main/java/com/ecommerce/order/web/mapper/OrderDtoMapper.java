package com.ecommerce.order.web.mapper;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.domain.aggregate.Order;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.order.domain.valueobject.Address;
import com.ecommerce.order.domain.valueobject.CustomerId;
import com.ecommerce.order.domain.valueobject.Money;
import com.ecommerce.order.web.dto.CreateOrderRequest;
import com.ecommerce.order.web.dto.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Order DTO Mapper
 * 
 * Maps between web DTOs and domain objects/application commands.
 * Implements the Data Mapper pattern for clean separation.
 * 
 * Design Patterns Applied:
 * - Data Mapper Pattern: Separates web and domain models
 * - Mapper Pattern: Converts between different object representations
 * 
 * Web Layer:
 * - Part of web adapter implementation
 * - Handles conversion between DTOs and domain/application models
 */
@Component
public class OrderDtoMapper {
    
    /**
     * Convert CreateOrderRequest to CreateOrderCommand
     * 
     * @param request create order request DTO
     * @param correlationId correlation ID for tracing
     * @return create order command
     */
    public CreateOrderCommand toCommand(CreateOrderRequest request, String correlationId) {
        if (request == null) {
            return null;
        }
        
        CustomerId customerId = CustomerId.of(request.getCustomerId());
        
        List<CreateOrderCommand.CreateOrderItemCommand> itemCommands = request.getItems().stream()
            .map(this::toItemCommand)
            .collect(Collectors.toList());
        
        Address shippingAddress = toAddress(request.getShippingAddress());
        
        return CreateOrderCommand.of(
            customerId,
            itemCommands,
            shippingAddress,
            request.getPaymentMethod(),
            correlationId
        );
    }
    
    /**
     * Convert Order domain aggregate to OrderResponse DTO
     * 
     * @param order domain order aggregate
     * @return order response DTO
     */
    public OrderResponse toResponse(Order order) {
        if (order == null) {
            return null;
        }
        
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
            .map(this::toItemResponse)
            .collect(Collectors.toList());
        
        OrderResponse.AddressResponse addressResponse = toAddressResponse(order.getShippingAddress());
        
        Money totalAmount = order.getTotalAmount();
        
        return new OrderResponse(
            order.getOrderId().value(),
            order.getCustomerId().value(),
            order.getStatus().name(),
            itemResponses,
            totalAmount.amount(),
            totalAmount.currency().getCurrencyCode(),
            addressResponse,
            order.getCreatedAt(),
            order.getLastModifiedAt(),
            order.getVersion()
        );
    }
    
    /**
     * Convert CreateOrderItemRequest to CreateOrderItemCommand
     * 
     * @param itemRequest item request DTO
     * @return item command
     */
    private CreateOrderCommand.CreateOrderItemCommand toItemCommand(CreateOrderRequest.CreateOrderItemRequest itemRequest) {
        Money unitPrice = Money.of(
            itemRequest.getUnitPrice(),
            Currency.getInstance(itemRequest.getCurrency())
        );
        
        return CreateOrderCommand.CreateOrderItemCommand.of(
            itemRequest.getProductId(),
            itemRequest.getProductName(),
            itemRequest.getQuantity(),
            unitPrice
        );
    }
    
    /**
     * Convert OrderItem domain entity to OrderItemResponse DTO
     * 
     * @param orderItem domain order item
     * @return item response DTO
     */
    private OrderResponse.OrderItemResponse toItemResponse(OrderItem orderItem) {
        Money unitPrice = orderItem.getUnitPrice();
        Money totalPrice = orderItem.getTotalPrice();
        
        return new OrderResponse.OrderItemResponse(
            orderItem.getProductId(),
            orderItem.getProductName(),
            orderItem.getQuantity(),
            unitPrice.amount(),
            totalPrice.amount(),
            unitPrice.currency().getCurrencyCode()
        );
    }
    
    /**
     * Convert AddressRequest to Address value object
     * 
     * @param addressRequest address request DTO
     * @return address value object
     */
    private Address toAddress(CreateOrderRequest.AddressRequest addressRequest) {
        return Address.of(
            addressRequest.getStreet(),
            addressRequest.getCity(),
            addressRequest.getCountry(),
            addressRequest.getPostalCode()
        );
    }
    
    /**
     * Convert Address value object to AddressResponse DTO
     * 
     * @param address address value object
     * @return address response DTO
     */
    private OrderResponse.AddressResponse toAddressResponse(Address address) {
        return new OrderResponse.AddressResponse(
            address.street(),
            address.city(),
            null, // state field doesn't exist in Address
            address.postalCode(),
            address.country()
        );
    }
}