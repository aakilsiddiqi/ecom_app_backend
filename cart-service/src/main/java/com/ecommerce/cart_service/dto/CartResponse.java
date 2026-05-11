package com.ecommerce.cart_service.dto;

import com.ecommerce.cart_service.entity.CartStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CartResponse {
    private UUID cartId;
    private UUID userId;
    private CartStatus status;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;
    private Integer totalItems;
    private String currency;
    private Instant updatedAt;
}
