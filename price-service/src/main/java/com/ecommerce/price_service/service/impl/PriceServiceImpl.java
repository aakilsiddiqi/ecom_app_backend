package com.ecommerce.price_service.service.impl;

import com.ecommerce.price_service.dto.CreatePriceRequest;
import com.ecommerce.price_service.dto.PriceResponse;
import com.ecommerce.price_service.entity.Price;
import com.ecommerce.price_service.exception.PriceNotFoundException;
import com.ecommerce.price_service.repo.PriceRepository;
import com.ecommerce.price_service.service.PriceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceServiceImpl implements PriceService {

    private final PriceRepository priceRepository;

    @Override
    @Transactional
    public PriceResponse createPrice(CreatePriceRequest request) {
        log.info("Creating price for product: {} variant: {}", request.getProductId(), request.getVariantId());

        BigDecimal discountPercent = computeDiscountPercent(request.getOriginalPrice(), request.getDiscountedPrice());

        Price price = Price.builder()
                .productId(request.getProductId())
                .variantId(request.getVariantId())
                .originalPrice(request.getOriginalPrice())
                .discountedPrice(request.getDiscountedPrice())
                .discountPercent(discountPercent)
                .currency(request.getCurrency())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .build();

        price = priceRepository.save(price);
        return mapToResponse(price);
    }

    @Override
    public PriceResponse getPriceById(UUID id) {
        log.info("Fetching price by id: {}", id);
        Price price = priceRepository.findById(id)
                .orElseThrow(() -> new PriceNotFoundException("Price not found with id: " + id));
        return mapToResponse(price);
    }

    @Override
    public PriceResponse getPriceByVariantId(UUID variantId) {
        log.info("Fetching price by variant id: {}", variantId);
        Price price = priceRepository.findByVariantId(variantId)
                .orElseThrow(() -> new PriceNotFoundException("Price not found for variant id: " + variantId));
        return mapToResponse(price);
    }

    @Override
    @Transactional
    public PriceResponse updatePrice(UUID id, CreatePriceRequest request) {
        log.info("Updating price with id: {}", id);
        Price price = priceRepository.findById(id)
                .orElseThrow(() -> new PriceNotFoundException("Price not found with id: " + id));

        if (request.getOriginalPrice() != null) price.setOriginalPrice(request.getOriginalPrice());
        if (request.getDiscountedPrice() != null) price.setDiscountedPrice(request.getDiscountedPrice());
        if (request.getCurrency() != null) price.setCurrency(request.getCurrency());
        if (request.getValidFrom() != null) price.setValidFrom(request.getValidFrom());
        if (request.getValidTo() != null) price.setValidTo(request.getValidTo());

        price.setDiscountPercent(computeDiscountPercent(price.getOriginalPrice(), price.getDiscountedPrice()));

        price = priceRepository.save(price);
        return mapToResponse(price);
    }

    @Override
    @Transactional
    public void deletePrice(UUID id) {
        log.info("Deleting price with id: {}", id);
        Price price = priceRepository.findById(id)
                .orElseThrow(() -> new PriceNotFoundException("Price not found with id: " + id));
        priceRepository.delete(price);
    }

    private BigDecimal computeDiscountPercent(BigDecimal original, BigDecimal discounted) {
        if (original == null || discounted == null || original.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return original.subtract(discounted)
                .divide(original, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private PriceResponse mapToResponse(Price price) {
        return PriceResponse.builder()
                .id(price.getId())
                .productId(price.getProductId())
                .variantId(price.getVariantId())
                .originalPrice(price.getOriginalPrice())
                .discountedPrice(price.getDiscountedPrice())
                .discountPercent(price.getDiscountPercent())
                .currency(price.getCurrency())
                .validFrom(price.getValidFrom())
                .validTo(price.getValidTo())
                .build();
    }
}
