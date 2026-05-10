package com.ecommerce.product_service.entity.response;

import com.ecommerce.product_service.entity.ProductStatus;
import com.ecommerce.product_service.entity.ProductType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Data
@Builder
public class ProductResponse {
    private UUID productId;
    private String name;
    private String brand;
    private String slug;
    private String sku;
    private ProductStatus status;   // DRAFT, ACTIVE, INACTIVE, DELETED
    private ProductType type;
    private String categoryId;
    private String thumbnailUrl;
    private List<String> tags;
    private List<VariantResponse> variants;
    private List<AttributeResponse> attributes;
    private List<MediaResponse> media;
    private Instant createdAt;
    private Instant updatedAt;
}
