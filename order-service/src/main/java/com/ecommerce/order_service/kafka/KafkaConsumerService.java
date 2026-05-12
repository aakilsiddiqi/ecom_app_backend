package com.ecommerce.order_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class KafkaConsumerService {

    private void setTraceId() {
        MDC.put("traceId", java.util.UUID.randomUUID().toString());
    }

    private void clearTraceId() {
        MDC.remove("traceId");
    }

    @KafkaListener(topics = "product.updated", groupId = "order-group")
    public void consumeProductUpdated(Map<String, Object> payload) {
        setTraceId();
        try {
            log.info("Received raw event on product.updated: {}", payload);
            UUID productId = UUID.fromString(payload.get("productId").toString());
            log.warn("Product {} updated — active orders may reference stale data", productId);
        } catch (Exception e) {
            log.error("Error processing product.updated event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }

    @KafkaListener(topics = "product.removed", groupId = "order-group")
    public void consumeProductRemoved(Map<String, Object> payload) {
        setTraceId();
        try {
            log.info("Received raw event on product.removed: {}", payload);
            UUID productId = UUID.fromString(payload.get("productId").toString());
            log.warn("Product {} removed — review active orders containing this product", productId);
        } catch (Exception e) {
            log.error("Error processing product.removed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }
}
