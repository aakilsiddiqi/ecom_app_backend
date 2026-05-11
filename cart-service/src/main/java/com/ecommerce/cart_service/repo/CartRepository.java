package com.ecommerce.cart_service.repo;

import com.ecommerce.cart_service.entity.Cart;
import com.ecommerce.cart_service.entity.CartStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUserId(UUID userId);
    Optional<Cart> findByUserIdAndStatus(UUID userId, CartStatus status);
}
