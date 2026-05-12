package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OrderItemRequest {
    @NotNull
    private UUID productId;
    @NotNull
    private UUID variantId;
    @NotBlank
    private String productName;
    @NotBlank
    private String variantSku;
    @NotBlank
    private String variantName;
    private String thumbnailUrl;
    @NotNull
    private BigDecimal priceAtPurchase;
    @NotNull
    @Min(1)
    private Integer quantity;
}
