package com.ecommerce.cart_service.service.impl;

import com.ecommerce.cart_service.dto.AddToCartRequest;
import com.ecommerce.cart_service.dto.CartItemResponse;
import com.ecommerce.cart_service.dto.CartResponse;
import com.ecommerce.cart_service.dto.UpdateCartItemRequest;
import com.ecommerce.cart_service.entity.Cart;
import com.ecommerce.cart_service.entity.CartItem;
import com.ecommerce.cart_service.entity.CartStatus;
import com.ecommerce.cart_service.exception.CartNotFoundException;
import com.ecommerce.cart_service.repo.CartItemRepository;
import com.ecommerce.cart_service.repo.CartRepository;
import com.ecommerce.cart_service.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    @Override
    @Transactional
    public CartResponse addToCart(AddToCartRequest request) {
        log.info("Adding to cart for user: {}", request.getUserId());

        Cart cart = cartRepository.findByUserIdAndStatus(request.getUserId(), CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userId(request.getUserId())
                            .status(CartStatus.ACTIVE)
                            .build();
                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getVariantId().equals(request.getVariantId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .productId(request.getProductId())
                    .variantId(request.getVariantId())
                    .productName(request.getProductName())
                    .variantName(request.getVariantName())
                    .variantSku(request.getVariantSku())
                    .thumbnailUrl(request.getThumbnailUrl())
                    .unitPrice(request.getUnitPrice())
                    .currency(request.getCurrency())
                    .quantity(request.getQuantity())
                    .lineTotal(request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())))
                    .build();
            cart.getItems().add(newItem);
        }

        cart = cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse getCartByUserId(UUID userId) {
        log.info("Fetching cart for user: {}", userId);
        Cart cart = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItem(UUID userId, UUID variantId, UpdateCartItemRequest request) {
        log.info("Updating cart item for user: {} variant: {}", userId, variantId);

        if (request.getQuantity() == 0) {
            return removeCartItem(userId, variantId);
        }

        Cart cart = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getVariantId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new CartNotFoundException("Item not found in cart"));

        item.setQuantity(request.getQuantity());
        item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

        cart = cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeCartItem(UUID userId, UUID variantId) {
        log.info("Removing cart item for user: {} variant: {}", userId, variantId);

        Cart cart = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));

        cart.getItems().removeIf(item -> item.getVariantId().equals(variantId));
        cart = cartRepository.save(cart);

        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart(UUID userId) {
        log.info("Clearing cart for user: {}", userId);

        Cart cart = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));

        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public CartResponse checkoutCart(UUID userId) {
        log.info("Checking out cart for user: {}", userId);

        Cart cart = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));

        cart.setStatus(CartStatus.CHECKED_OUT);
        cart = cartRepository.save(cart);

        return mapToResponse(cart);
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> CartItemResponse.builder()
                        .cartItemId(item.getId())
                        .productId(item.getProductId())
                        .variantId(item.getVariantId())
                        .productName(item.getProductName())
                        .variantName(item.getVariantName())
                        .variantSku(item.getVariantSku())
                        .thumbnailUrl(item.getThumbnailUrl())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .lineTotal(item.getLineTotal())
                        .currency(item.getCurrency())
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalAmount = itemResponses.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = itemResponses.stream()
                .mapToInt(CartItemResponse::getQuantity)
                .sum();

        String currency = itemResponses.isEmpty() ? null : itemResponses.get(0).getCurrency();

        return CartResponse.builder()
                .cartId(cart.getId())
                .userId(cart.getUserId())
                .status(cart.getStatus())
                .items(itemResponses)
                .totalAmount(totalAmount)
                .totalItems(totalItems)
                .currency(currency)
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
