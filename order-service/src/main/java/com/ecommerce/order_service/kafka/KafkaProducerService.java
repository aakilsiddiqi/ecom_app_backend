package com.ecommerce.order_service.kafka;

import com.ecommerce.order_service.dto.OrderEvent;
import com.ecommerce.order_service.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderEvent(Order order, String eventType) {
        OrderEvent event = OrderEvent.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .cartId(order.getCartId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .eventType(eventType)
                .timestamp(Instant.now().toString())
                .build();

        String topic = "order.placed";
        if ("ORDER_CONFIRMED".equals(eventType)) {
            topic = "order.confirmed";
        }

        log.info("Publishing {} event to topic: {} for order: {}", eventType, topic, order.getId());
        kafkaTemplate.send(topic, event);
    }
}
