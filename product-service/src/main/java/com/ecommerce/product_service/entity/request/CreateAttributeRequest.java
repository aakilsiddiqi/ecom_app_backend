package com.ecommerce.product_service.entity.request;

import lombok.Data;

@Data
public class CreateAttributeRequest {
    private String attributeKey;
    private String attributeValue;
    private String attributeGroup;
    private Integer displayOrder;
    private Boolean isFilterable;
    private Boolean isSearchable;
}
