package com.ecommerce.product_service.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishProductUpdated(UUID productId, String productName) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("productId", productId);
        payload.put("productName", productName);
        payload.put("eventType", "PRODUCT_UPDATED");
        payload.put("timestamp", Instant.now().toString());

        log.info("Publishing product.updated event for productId: {}", productId);
        kafkaTemplate.send("product.updated", payload);
    }

    public void publishProductRemoved(UUID productId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("productId", productId);
        payload.put("eventType", "PRODUCT_REMOVED");
        payload.put("timestamp", Instant.now().toString());

        log.info("Publishing product.removed event for productId: {}", productId);
        kafkaTemplate.send("product.removed", payload);
    }
}
