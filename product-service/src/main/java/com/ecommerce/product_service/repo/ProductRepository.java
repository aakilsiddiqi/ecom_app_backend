package com.ecommerce.product_service.repo;

import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySlug(String slug);
    Optional<Product> findByIdAndStatus(UUID id, ProductStatus status);
    List<Product> findAllByStatus(ProductStatus status);
    boolean existsBySlug(String slug);
}
