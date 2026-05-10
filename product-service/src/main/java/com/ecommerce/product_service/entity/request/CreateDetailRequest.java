package com.ecommerce.product_service.entity.request;

import lombok.Data;

import java.util.List;
import java.util.Map;
@Data
public class CreateDetailRequest {
    private String description;
    private Map<String, Object> specs;
    private List<String> highlights;
    private List<String> whatsInTheBox;
}
