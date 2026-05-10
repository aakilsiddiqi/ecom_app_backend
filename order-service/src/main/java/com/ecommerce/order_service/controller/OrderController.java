package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.dto.OrderEvent;
import com.ecommerce.order_service.service.KafkaProducerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final KafkaProducerService producerService;

    public OrderController(KafkaProducerService producerService) {
        this.producerService = producerService;
    }

    @PostMapping
    public String createOrder(@RequestBody OrderEvent event) {
        producerService.sendMessage("test-topic", event);
        return "Order sent to Kafka";
    }
    @GetMapping("/test")
    public String testing(){
        return "Testing success";
    }
}
