package com.ecommerce.order_service.dto;

import lombok.Data;

@Data
public class OrderEvent {
    private String orderId;
    private String status;
}
