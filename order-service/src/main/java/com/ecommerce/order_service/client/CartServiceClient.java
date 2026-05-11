package com.ecommerce.order_service.client;

import com.ecommerce.order_service.dto.CartCheckoutResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.UUID;

@FeignClient(name = "cart-service", url = "${cart-service.url}")
public interface CartServiceClient {

    @PostMapping("/v1/cart/{userId}/checkout")
    CartCheckoutResponse checkoutCart(@PathVariable("userId") UUID userId);
}
