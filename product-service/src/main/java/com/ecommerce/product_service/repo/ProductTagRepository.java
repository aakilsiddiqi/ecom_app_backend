package com.ecommerce.product_service.repo;

import com.ecommerce.product_service.entity.ProductTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductTagRepository extends JpaRepository<ProductTag, UUID> {
    List<ProductTag> findAllByProductId(UUID productId);
    void deleteAllByProductId(UUID productId);
}
