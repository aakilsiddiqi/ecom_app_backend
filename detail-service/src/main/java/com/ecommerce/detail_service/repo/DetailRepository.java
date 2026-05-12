package com.ecommerce.detail_service.repo;

import com.ecommerce.detail_service.entity.ProductDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DetailRepository extends JpaRepository<ProductDetail, UUID> {
    Optional<ProductDetail> findByVariantId(UUID variantId);
    Optional<ProductDetail> findByProductId(UUID productId);
}
