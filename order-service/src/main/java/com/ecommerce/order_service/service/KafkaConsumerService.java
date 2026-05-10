package com.ecommerce.order_service.service;

import com.ecommerce.order_service.dto.OrderEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @KafkaListener(topics = "test-topic", groupId = "my-group")
    public void consume(OrderEvent event) {
        System.out.println("Received message: " + event.getOrderId() + " - " + event.getStatus());
    }
}
