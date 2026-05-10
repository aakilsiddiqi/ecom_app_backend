package com.ecommerce.product_service.entity.request;

import com.ecommerce.product_service.entity.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
@Data
public class CreateProductRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String brand;

    private String slug;          // Optional — auto generated if not sent

    @NotNull
    private ProductType type;     // PHYSICAL, DIGITAL, SUBSCRIPTION

    private String categoryId;
    private String thumbnailUrl;
    private List<String> tags;

    @NotEmpty
    private List<CreateVariantRequest> variants;

    private List<CreateAttributeRequest> attributes;
    private List<CreateMediaRequest> media;
}
