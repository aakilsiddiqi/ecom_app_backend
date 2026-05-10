package com.ecommerce.product_service.repo;

import com.ecommerce.product_service.entity.ProductMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductMediaRepository extends JpaRepository<ProductMedia, UUID> {
    List<ProductMedia> findAllByProductId(UUID productId);
    void deleteAllByProductId(UUID productId);
}