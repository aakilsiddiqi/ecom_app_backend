package com.ecommerce.product_service.entity.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;
@Data
public class CreateVariantRequest {
    @NotBlank
    private String variantName;               // "Black / 128GB"
    private Map<String, String> optionValues; // { "color": "Black", "storage": "128GB" }

    @NotNull
    private CreatePriceRequest price;         // Forwarded to Price Service

    @NotNull
    private CreateDetailRequest details;      // Forwarded to Detail Service

    private List<String> mediaUrls;
}
