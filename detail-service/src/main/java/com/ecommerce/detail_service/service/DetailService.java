package com.ecommerce.detail_service.service;

import com.ecommerce.detail_service.dto.CreateDetailRequest;
import com.ecommerce.detail_service.dto.DetailResponse;

import java.util.UUID;

public interface DetailService {
    DetailResponse createDetail(CreateDetailRequest request);
    DetailResponse getDetailById(UUID id);
    DetailResponse getDetailByVariantId(UUID variantId);
    DetailResponse updateDetail(UUID id, CreateDetailRequest request);
    void deleteDetail(UUID id);
}
