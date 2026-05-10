package com.ecommerce.product_service.entity.response;

import com.ecommerce.product_service.entity.MediaTypes;
import lombok.Data;

import java.util.UUID;

@Data
public class MediaResponse {
    private UUID mediaId;
    private MediaTypes mediaType;
    private String url;
    private String altText;
    private Integer displayOrder;
    private Boolean isPrimary;
}
