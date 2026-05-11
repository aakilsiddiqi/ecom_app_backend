package com.ecommerce.product_service.clients;

import com.ecommerce.product_service.entity.request.CreatePriceRequest;
import com.ecommerce.product_service.entity.response.PriceResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@FeignClient(name = "price-service", url = "${price-service.url}")
public interface PriceServiceClient {

    @PostMapping("/v1/prices")
    PriceResponse createPrice(@RequestBody CreatePriceRequest request);

    @GetMapping("/v1/prices/{id}")
    PriceResponse getPrice(@PathVariable("id") UUID id);

    @PutMapping("/v1/prices/{id}")
    PriceResponse updatePrice(@PathVariable("id") UUID id,
                              @RequestBody CreatePriceRequest request);

    @DeleteMapping("/v1/prices/{id}")
    void deletePrice(@PathVariable("id") UUID id);
}
