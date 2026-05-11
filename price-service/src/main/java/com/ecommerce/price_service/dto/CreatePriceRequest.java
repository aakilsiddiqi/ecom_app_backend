package com.ecommerce.price_service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class CreatePriceRequest {
    private UUID productId;
    private UUID variantId;
    private BigDecimal originalPrice;
    private BigDecimal discountedPrice;
    private String currency;
    private Instant validFrom;
    private Instant validTo;
}
