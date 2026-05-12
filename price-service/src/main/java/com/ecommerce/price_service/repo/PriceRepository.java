package com.ecommerce.price_service.repo;

import com.ecommerce.price_service.entity.Price;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PriceRepository extends JpaRepository<Price, UUID> {
    Optional<Price> findByVariantId(UUID variantId);
    Optional<Price> findByProductId(UUID productId);
}
