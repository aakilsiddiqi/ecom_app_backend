package com.ecommerce.product_service.entity.request;

import lombok.Data;

import java.util.UUID;

@Data
public class UpdateAttributeRequest {

    private UUID attributeId;    // If present → update existing
    // If null → add as new attribute

    private String attributeKey;
    private String attributeValue;
    private String attributeGroup;
    private Integer displayOrder;
    private Boolean isFilterable;
    private Boolean isSearchable;
}