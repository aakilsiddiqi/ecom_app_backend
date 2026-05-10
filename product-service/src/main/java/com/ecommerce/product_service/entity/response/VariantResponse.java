package com.ecommerce.product_service.entity.response;

import com.ecommerce.product_service.entity.VariantStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class VariantResponse {
    private UUID variantId;
    private String variantName;
    private String variantSku;
    private VariantStatus status;
    private Map<String, String> optionValues;
    private PriceResponse price;       // Enriched from Price Service
    private DetailResponse details;    // Enriched from Detail Service
    private Instant createdAt;
}

