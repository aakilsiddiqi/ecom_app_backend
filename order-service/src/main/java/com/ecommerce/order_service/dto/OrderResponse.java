package com.ecommerce.order_service.dto;

import com.ecommerce.order_service.entity.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class OrderResponse {
    private UUID orderId;
    private UUID userId;
    private UUID cartId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String currency;
    private String paymentMethod;
    private ShippingAddressDto shippingAddress;
    private List<OrderItemResponse> items;
    private Instant placedAt;
}
