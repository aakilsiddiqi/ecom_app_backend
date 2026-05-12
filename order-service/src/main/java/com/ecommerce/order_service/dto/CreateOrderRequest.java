package com.ecommerce.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateOrderRequest {
    @NotNull
    private UUID userId;
    @NotNull
    private UUID cartId;
    @NotBlank
    private String paymentMethod;
    @NotBlank
    private String currency;

    @NotNull
    @Valid
    private ShippingAddressDto shippingAddress;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
}
