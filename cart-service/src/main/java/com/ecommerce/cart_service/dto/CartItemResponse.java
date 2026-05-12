package com.ecommerce.cart_service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class CartItemResponse {
    private UUID cartItemId;
    private UUID productId;
    private UUID variantId;
    private String productName;
    private String variantName;
    private String variantSku;
    private String thumbnailUrl;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
    private String currency;
}
