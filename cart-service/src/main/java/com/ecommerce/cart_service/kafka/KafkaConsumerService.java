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
        try {
            log.info("Received raw event on product.updated: {}", payload);
            UUID productId = UUID.fromString(payload.get("productId").toString());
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
        try {
            log.info("Received raw event on product.removed: {}", payload);
            UUID productId = UUID.fromString(payload.get("productId").toString());

            log.info("Product removed event received for productId: {}", productId);

            int deletedCount = cartItemRepository.deleteAllByProductId(productId);
            log.info("Removed {} items from carts due to product removal", deletedCount);

        } catch (Exception e) {
            log.error("Failed to process product.removed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }
}
