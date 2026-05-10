package com.ecommerce.product_service.entity.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
@Data
public class CreatePriceRequest {
    private String originalPrice;
    private BigDecimal discountedPrice;
    private String currency;
    private Instant validFrom;   // Nullable
    private Instant validTo;
}
