package com.ecommerce.notification_service.kafka;

import com.ecommerce.notification_service.entity.Notification;
import com.ecommerce.notification_service.repo.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final NotificationRepository notificationRepository;

    private void setTraceId() {
        MDC.put("traceId", java.util.UUID.randomUUID().toString());
    }

    private void clearTraceId() {
        MDC.remove("traceId");
    }

    @KafkaListener(topics = "order.placed", groupId = "notification-group")
    public void consumeOrderPlaced(Map<String, Object> payload) {
        setTraceId();
        UUID orderId  = extractUUID(payload, "orderId");
        UUID userId   = extractUUID(payload, "userId");
        if (orderId == null || userId == null) return;
        try {
            log.info("Received raw event on order.placed: {}", payload);

            String eventType = payload.get("eventType").toString();
            String currency = payload.get("currency") != null ? payload.get("currency").toString() : "";
            BigDecimal totalAmount = payload.get("totalAmount") != null ? new BigDecimal(payload.get("totalAmount").toString()) : BigDecimal.ZERO;

            String message;
            if ("ORDER_PLACED".equals(eventType)) {
                message = String.format("Your order %s has been placed. Total: %s %s", orderId, currency, totalAmount);
            } else if ("ORDER_CANCELLED".equals(eventType)) {
                message = String.format("Your order %s has been cancelled.", orderId);
            } else {
                log.warn("Unknown event type on order.placed topic: {}", eventType);
                return;
            }

            Notification notification = Notification.builder()
                    .eventType(eventType)
                    .referenceId(orderId)
                    .userId(userId)
                    .channel("EMAIL")
                    .status("SENT")
                    .message(message)
                    .sentAt(Instant.now())
                    .build();

            notificationRepository.save(notification);
            log.info("Notification sent for order event: {} userId: {}", eventType, userId);

        } catch (Exception e) {
            log.error("Failed to process order.placed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }

    @KafkaListener(topics = "order.confirmed", groupId = "notification-group")
    public void consumeOrderConfirmed(Map<String, Object> payload) {
        setTraceId();
        try {
            log.info("Received raw event on order.confirmed: {}", payload);

            String eventType = payload.get("eventType").toString();
            UUID orderId = UUID.fromString(payload.get("orderId").toString());
            UUID userId = UUID.fromString(payload.get("userId").toString());

            String message = String.format("Great news! Your order %s has been confirmed.", orderId);

            Notification notification = Notification.builder()
                    .eventType(eventType)
                    .referenceId(orderId)
                    .userId(userId)
                    .channel("EMAIL")
                    .status("SENT")
                    .message(message)
                    .sentAt(Instant.now())
                    .build();

            notificationRepository.save(notification);
            log.info("Notification sent for order.confirmed: {}", orderId);

        } catch (Exception e) {
            log.error("Failed to process order.confirmed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }

    @KafkaListener(topics = "product.updated", groupId = "notification-group")
    public void consumeProductUpdated(Map<String, Object> payload) {
        setTraceId();
        try {
            log.info("Received raw event on product.updated: {}", payload);

            String eventType = payload.get("eventType").toString();
            UUID productId = UUID.fromString(payload.get("productId").toString());

            String message = String.format("A product you may be interested in has been updated: %s", productId);

            Notification notification = Notification.builder()
                    .eventType(eventType)
                    .referenceId(productId)
                    .userId(null)
                    .channel("EMAIL")
                    .status("SENT")
                    .message(message)
                    .sentAt(Instant.now())
                    .build();

            notificationRepository.save(notification);
            log.info("Notification logged for product.updated: {}", productId);

        } catch (Exception e) {
            log.error("Failed to process product.updated event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }

    @KafkaListener(topics = "product.removed", groupId = "notification-group")
    public void consumeProductRemoved(Map<String, Object> payload) {
        setTraceId();
        try {
            log.info("Received raw event on product.removed: {}", payload);

            String eventType = payload.get("eventType").toString();
            UUID productId = UUID.fromString(payload.get("productId").toString());

            String message = String.format("Product %s is no longer available.", productId);

            Notification notification = Notification.builder()
                    .eventType(eventType)
                    .referenceId(productId)
                    .userId(null)
                    .channel("EMAIL")
                    .status("SENT")
                    .message(message)
                    .sentAt(Instant.now())
                    .build();

            notificationRepository.save(notification);
            log.info("Notification logged for product.removed: {}", productId);

        } catch (Exception e) {
            log.error("Failed to process product.removed event: {}", e.getMessage(), e);
        } finally {
            clearTraceId();
        }
    }
    private UUID extractUUID(Map<String, Object> payload, String key) {
        Object raw = payload.get(key);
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
