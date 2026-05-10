package com.ecommerce.product_service.clients;

import com.ecommerce.product_service.entity.request.CreatePriceRequest;
import com.ecommerce.product_service.entity.response.PriceResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "price-service", url = "${price-service.url}")
public interface PriceServiceClient {

    @PostMapping("/prices")
    PriceResponse createPrice(@RequestBody CreatePriceRequest request);

    @GetMapping("/prices/{priceRef}")
    PriceResponse getPrice(@PathVariable String priceRef);

    @PutMapping("/prices/{priceRef}")
    PriceResponse updatePrice(@PathVariable String priceRef,
                              @RequestBody CreatePriceRequest request);

    @DeleteMapping("/prices/{priceRef}")
    void deletePrice(@PathVariable String priceRef);
}
