package com.ecommerce.detail_service.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class DetailResponse {
    private UUID id;
    private UUID productId;
    private UUID variantId;
    private String description;
    private Map<String, Object> specs;
    private List<String> highlights;
    private List<String> whatsInTheBox;
}
