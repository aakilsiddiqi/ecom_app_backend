package com.ecommerce.product_service.entity.request;

import com.ecommerce.product_service.entity.MediaTypes;
import lombok.Data;

@Data
public class CreateMediaRequest {
    private MediaTypes mediaType;  // IMAGE, VIDEO, DOCUMENT
    private String url;
    private String altText;
    private Integer displayOrder;
    private Boolean isPrimary;
}
