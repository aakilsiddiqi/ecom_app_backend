package com.ecommerce.order_service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class OrderEvent {
    private UUID orderId;
    private UUID userId;
    private UUID cartId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private String eventType;
    private String timestamp;
}
