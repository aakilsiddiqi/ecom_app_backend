package com.ecommerce.detail_service.service.impl;

import com.ecommerce.detail_service.dto.CreateDetailRequest;
import com.ecommerce.detail_service.dto.DetailResponse;
import com.ecommerce.detail_service.entity.ProductDetail;
import com.ecommerce.detail_service.exception.DetailNotFoundException;
import com.ecommerce.detail_service.repo.DetailRepository;
import com.ecommerce.detail_service.service.DetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DetailServiceImpl implements DetailService {

    private final DetailRepository detailRepository;

    @Override
    @Transactional
    public DetailResponse createDetail(CreateDetailRequest request) {
        log.info("Creating detail for product: {} variant: {}", request.getProductId(), request.getVariantId());

        ProductDetail detail = ProductDetail.builder()
                .productId(request.getProductId())
                .variantId(request.getVariantId())
                .description(request.getDescription())
                .build();

        detail.setSpecs(request.getSpecs());
        detail.setHighlights(request.getHighlights());
        detail.setWhatsInTheBox(request.getWhatsInTheBox());

        detail = detailRepository.save(detail);
        return mapToResponse(detail);
    }

    @Override
    public DetailResponse getDetailById(UUID id) {
        log.info("Fetching detail by id: {}", id);
        ProductDetail detail = detailRepository.findById(id)
                .orElseThrow(() -> new DetailNotFoundException("Detail not found with id: " + id));
        return mapToResponse(detail);
    }

    @Override
    public DetailResponse getDetailByVariantId(UUID variantId) {
        log.info("Fetching detail by variant id: {}", variantId);
        ProductDetail detail = detailRepository.findByVariantId(variantId)
                .orElseThrow(() -> new DetailNotFoundException("Detail not found for variant id: " + variantId));
        return mapToResponse(detail);
    }

    @Override
    @Transactional
    public DetailResponse updateDetail(UUID id, CreateDetailRequest request) {
        log.info("Updating detail with id: {}", id);
        ProductDetail detail = detailRepository.findById(id)
                .orElseThrow(() -> new DetailNotFoundException("Detail not found with id: " + id));

        if (request.getDescription() != null) detail.setDescription(request.getDescription());
        if (request.getSpecs() != null) detail.setSpecs(request.getSpecs());
        if (request.getHighlights() != null) detail.setHighlights(request.getHighlights());
        if (request.getWhatsInTheBox() != null) detail.setWhatsInTheBox(request.getWhatsInTheBox());

        detail = detailRepository.save(detail);
        return mapToResponse(detail);
    }

    @Override
    @Transactional
    public void deleteDetail(UUID id) {
        log.info("Deleting detail with id: {}", id);
        ProductDetail detail = detailRepository.findById(id)
                .orElseThrow(() -> new DetailNotFoundException("Detail not found with id: " + id));
        detailRepository.delete(detail);
    }

    private DetailResponse mapToResponse(ProductDetail detail) {
        return DetailResponse.builder()
                .id(detail.getId())
                .productId(detail.getProductId())
                .variantId(detail.getVariantId())
                .description(detail.getDescription())
                .specs(detail.getSpecs())
                .highlights(detail.getHighlights())
                .whatsInTheBox(detail.getWhatsInTheBox())
                .build();
    }
}
