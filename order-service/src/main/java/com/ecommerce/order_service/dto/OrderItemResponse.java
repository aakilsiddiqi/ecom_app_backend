package com.ecommerce.order_service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class OrderItemResponse {
    private UUID id;
    private UUID productId;
    private UUID variantId;
    private String productName;
    private String variantSku;
    private String variantName;
    private String thumbnailUrl;
    private BigDecimal priceAtPurchase;
    private Integer quantity;
    private BigDecimal lineTotal;
}
