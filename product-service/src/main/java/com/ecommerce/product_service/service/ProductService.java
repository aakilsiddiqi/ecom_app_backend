package com.ecommerce.product_service.service;

import com.ecommerce.product_service.entity.ProductStatus;
import com.ecommerce.product_service.entity.request.CreateProductRequest;
import com.ecommerce.product_service.entity.request.CreateVariantRequest;
import com.ecommerce.product_service.entity.request.UpdateProductRequest;
import com.ecommerce.product_service.entity.response.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductResponse createProduct(CreateProductRequest request);
    ProductResponse getProductById(UUID productId);
    ProductResponse getProductBySlug(String slug);
    List<ProductResponse> getAllProducts();
    ProductResponse updateProduct(UUID productId, UpdateProductRequest request);
    void deleteProduct(UUID productId);

    // Status management
    ProductResponse updateProductStatus(UUID productId, ProductStatus status);

    // Variant operations
    ProductResponse addVariant(UUID productId, CreateVariantRequest request);
    ProductResponse removeVariant(UUID productId, UUID variantId);
}
