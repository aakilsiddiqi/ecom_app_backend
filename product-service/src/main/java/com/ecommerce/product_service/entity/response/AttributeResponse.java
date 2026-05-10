package com.ecommerce.product_service.entity.response;

import lombok.Data;

import java.util.UUID;
@Data
public class AttributeResponse {
    private UUID attributeId;
    private String attributeKey;
    private String attributeValue;
    private String attributeGroup;
    private Integer displayOrder;
    private Boolean isFilterable;
    private Boolean isSearchable;
}
