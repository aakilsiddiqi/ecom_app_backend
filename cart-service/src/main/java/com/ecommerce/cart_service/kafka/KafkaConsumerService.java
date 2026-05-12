package com.ecommerce.cart_service.kafka;

import com.ecommerce.cart_service.repo.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final CartItemRepository cartItemRepository;

    private void setTraceId() {
        MDC.put("traceId", java.util.UUID.randomUUID().toString());
    }

    private void clearTraceId() {
        MDC.remove("traceId");
    }

    @KafkaListener(topics = "product.updated", groupId = "cart-group")
    @Transactional
    public void consumeProductUpdated(Map<String, Object> payload) {
        setTraceId();

        final UUID productId = extractUUID(payload, "productId");
        if (productId == null) return;
        try {
            log.info("Received raw event on product.updated: {}", payload);
            String productName = payload.get("productName").toString();

            log.info("Product updated event received for productId: {}", productId);

            cartItemRepository.findAll().stream()
                    .filter(item -> item.getProductId().equals(productId))
                    .forEach(item -> {
                        item.setProductName(productName);
                        cartItemRepository.save(item);
                    });

        } catch (Exception e) {
            log.error("Failed to process product.updated event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }

    @KafkaListener(topics = "product.removed", groupId = "cart-group")
    @Transactional
    public void consumeProductRemoved(Map<String, Object> payload) {
        setTraceId();
        final UUID productId = extractUUID(payload, "productId");
        if (productId == null) return;
        try {
            log.info("Received raw event on product.removed: {}", payload);

            log.info("Product removed event received for productId: {}", productId);

            int deletedCount = cartItemRepository.deleteAllByProductId(productId);
            log.info("Removed {} items from carts due to product removal", deletedCount);

        } catch (Exception e) {
            log.error("Failed to process product.removed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }
    private UUID extractUUID(Map<String, Object> payload, String key) {
        final Object raw = payload.get(key);
        if (raw == null) {
            log.warn("Missing '{}' in Kafka payload, skipping.", key);
            return null;
        }
        try {
            return UUID.fromString(raw.toString());
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format for '{}' in Kafka payload: {}", key, raw);
            return null;
        }
    }
}
