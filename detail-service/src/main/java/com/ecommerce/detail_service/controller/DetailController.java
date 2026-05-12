package com.ecommerce.detail_service.controller;

import com.ecommerce.detail_service.dto.CreateDetailRequest;
import com.ecommerce.detail_service.dto.DetailResponse;
import com.ecommerce.detail_service.service.DetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/details")
@RequiredArgsConstructor
public class DetailController {

    private final DetailService detailService;

    @PostMapping
    public ResponseEntity<DetailResponse> createDetail(@RequestBody CreateDetailRequest request) {
        return new ResponseEntity<>(detailService.createDetail(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetailResponse> getDetailById(@PathVariable UUID id) {
        return ResponseEntity.ok(detailService.getDetailById(id));
    }

    @GetMapping("/variant/{variantId}")
    public ResponseEntity<DetailResponse> getDetailByVariantId(@PathVariable UUID variantId) {
        return ResponseEntity.ok(detailService.getDetailByVariantId(variantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetailResponse> updateDetail(@PathVariable UUID id, @RequestBody CreateDetailRequest request) {
        return ResponseEntity.ok(detailService.updateDetail(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDetail(@PathVariable UUID id) {
        detailService.deleteDetail(id);
        return ResponseEntity.noContent().build();
    }
}
