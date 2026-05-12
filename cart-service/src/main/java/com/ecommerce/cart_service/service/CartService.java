package com.ecommerce.cart_service.service;

import com.ecommerce.cart_service.dto.AddToCartRequest;
import com.ecommerce.cart_service.dto.CartResponse;
import com.ecommerce.cart_service.dto.UpdateCartItemRequest;

import java.util.UUID;

public interface CartService {
    CartResponse addToCart(AddToCartRequest request);
    CartResponse getCartByUserId(UUID userId);
    CartResponse updateCartItem(UUID userId, UUID variantId, UpdateCartItemRequest request);
    CartResponse removeCartItem(UUID userId, UUID variantId);
    void clearCart(UUID userId);
    CartResponse checkoutCart(UUID userId);
}
