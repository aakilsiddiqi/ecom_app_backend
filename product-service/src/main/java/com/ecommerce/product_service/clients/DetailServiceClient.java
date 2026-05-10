package com.ecommerce.product_service.clients;

import com.ecommerce.product_service.entity.request.CreateDetailRequest;
import com.ecommerce.product_service.entity.response.DetailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "detail-service", url = "${detail-service.url}")
public interface DetailServiceClient {

    @PostMapping("/details")
    DetailResponse createDetail(@RequestBody CreateDetailRequest request);

    @GetMapping("/details/{detailRef}")
    DetailResponse getDetail(@PathVariable String detailRef);

    @PutMapping("/details/{detailRef}")
    DetailResponse updateDetail(@PathVariable String detailRef,
                                @RequestBody CreateDetailRequest request);

    @DeleteMapping("/details/{detailRef}")
    void deleteDetail(@PathVariable String detailRef);
}
