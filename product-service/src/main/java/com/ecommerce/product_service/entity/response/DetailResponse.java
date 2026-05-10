package com.ecommerce.product_service.entity.response;

import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class DetailResponse {
    private UUID detailId;          // MongoDB ObjectId — becomes detailServiceRef
    private UUID variantId;
    private String description;
    private Map<String, Object> specs;
    private List<String> highlights;
    private List<String> whatsInTheBox;
}
