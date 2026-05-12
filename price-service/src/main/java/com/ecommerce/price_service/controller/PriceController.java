package com.ecommerce.price_service.controller;

import com.ecommerce.price_service.dto.CreatePriceRequest;
import com.ecommerce.price_service.dto.PriceResponse;
import com.ecommerce.price_service.service.PriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @PostMapping
    public ResponseEntity<PriceResponse> createPrice(@RequestBody CreatePriceRequest request) {
        return new ResponseEntity<>(priceService.createPrice(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PriceResponse> getPriceById(@PathVariable UUID id) {
        return ResponseEntity.ok(priceService.getPriceById(id));
    }

    @GetMapping("/variant/{variantId}")
    public ResponseEntity<PriceResponse> getPriceByVariantId(@PathVariable UUID variantId) {
        return ResponseEntity.ok(priceService.getPriceByVariantId(variantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PriceResponse> updatePrice(@PathVariable UUID id, @RequestBody CreatePriceRequest request) {
        return ResponseEntity.ok(priceService.updatePrice(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrice(@PathVariable UUID id) {
        priceService.deletePrice(id);
        return ResponseEntity.noContent().build();
    }
}
