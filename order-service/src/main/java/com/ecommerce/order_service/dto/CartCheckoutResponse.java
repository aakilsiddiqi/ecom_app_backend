package com.ecommerce.order_service.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CartCheckoutResponse {
    private UUID cartId;
    private String status;
}
