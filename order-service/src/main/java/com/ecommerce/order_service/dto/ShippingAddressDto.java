package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShippingAddressDto {
    @NotBlank
    private String fullName;
    @NotBlank
    private String addressLine1;
    @NotBlank
    private String city;
    @NotBlank
    private String state;
    @NotBlank
    private String pincode;
    @NotBlank
    private String phone;
}
