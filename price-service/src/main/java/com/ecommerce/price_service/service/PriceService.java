package com.ecommerce.price_service.service;

import com.ecommerce.price_service.dto.CreatePriceRequest;
import com.ecommerce.price_service.dto.PriceResponse;

import java.util.UUID;

public interface PriceService {
    PriceResponse createPrice(CreatePriceRequest request);
    PriceResponse getPriceById(UUID id);
    PriceResponse getPriceByVariantId(UUID variantId);
    PriceResponse updatePrice(UUID id, CreatePriceRequest request);
    void deletePrice(UUID id);
}
