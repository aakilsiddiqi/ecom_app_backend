package com.ecommerce.cart_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class AddToCartRequest {
    @NotNull
    private UUID userId;
    @NotNull
    private UUID productId;
    @NotNull
    private UUID variantId;

    private String productName;
    private String variantName;
    private String variantSku;
    private String thumbnailUrl;

    @NotNull
    private BigDecimal unitPrice;
    private String currency;

    @NotNull
    @Min(1)
    private Integer quantity;
}
