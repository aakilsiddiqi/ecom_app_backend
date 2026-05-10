package com.ecommerce.product_service.entity.request;

import com.ecommerce.product_service.entity.ProductType;
import lombok.Data;

import java.util.List;

@Data
public class UpdateProductRequest {
    private String name;
    private String brand;
    private String slug;
    private ProductType type;
    private String categoryId;
    private String thumbnailUrl;

    private List<String> tags;

    private List<UpdateAttributeRequest> attributes;
    private List<UpdateMediaRequest> media;
}
