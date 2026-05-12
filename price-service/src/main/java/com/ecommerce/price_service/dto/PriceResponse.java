package com.ecommerce.price_service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class PriceResponse {
    private UUID id;
    private UUID productId;
    private UUID variantId;
    private BigDecimal originalPrice;
    private BigDecimal discountedPrice;
    private BigDecimal discountPercent;
    private String currency;
    private Instant validFrom;
    private Instant validTo;
}
