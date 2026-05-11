package com.ecommerce.cart_service.controller;

import com.ecommerce.cart_service.dto.AddToCartRequest;
import com.ecommerce.cart_service.dto.CartResponse;
import com.ecommerce.cart_service.dto.UpdateCartItemRequest;
import com.ecommerce.cart_service.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(@RequestBody AddToCartRequest request) {
        return new ResponseEntity<>(cartService.addToCart(request), HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> getCartByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    @PatchMapping("/{userId}/items/{variantId}")
    public ResponseEntity<CartResponse> updateCartItem(@PathVariable UUID userId,
                                                       @PathVariable UUID variantId,
                                                       @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(cartService.updateCartItem(userId, variantId, request));
    }

    @DeleteMapping("/{userId}/items/{variantId}")
    public ResponseEntity<CartResponse> removeCartItem(@PathVariable UUID userId,
                                                       @PathVariable UUID variantId) {
        return ResponseEntity.ok(cartService.removeCartItem(userId, variantId));
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Void> clearCart(@PathVariable UUID userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/checkout")
    public ResponseEntity<CartResponse> checkoutCart(@PathVariable UUID userId) {
        return ResponseEntity.ok(cartService.checkoutCart(userId));
    }
}
