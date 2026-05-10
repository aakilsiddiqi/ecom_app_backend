package com.ecommerce.product_service.entity.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Data
public class PriceResponse {
    private UUID priceId;         // This becomes priceServiceRef
    private BigDecimal originalPrice;
    private BigDecimal discountedPrice;
    private BigDecimal discountPercent;
    private String currency;
    private Instant validFrom;
    private Instant validTo;
}
