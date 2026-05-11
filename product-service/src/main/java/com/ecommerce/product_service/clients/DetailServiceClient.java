package com.ecommerce.product_service.clients;

import com.ecommerce.product_service.entity.request.CreateDetailRequest;
import com.ecommerce.product_service.entity.response.DetailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@FeignClient(name = "detail-service", url = "${detail-service.url}")
public interface DetailServiceClient {

    @PostMapping("/v1/details")
    DetailResponse createDetail(@RequestBody CreateDetailRequest request);

    @GetMapping("/v1/details/{id}")
    DetailResponse getDetail(@PathVariable("id") UUID id);

    @PutMapping("/v1/details/{id}")
    DetailResponse updateDetail(@PathVariable("id") UUID id,
                                @RequestBody CreateDetailRequest request);

    @DeleteMapping("/v1/details/{id}")
    void deleteDetail(@PathVariable("id") UUID id);
}
