package com.ecommerce.product_service.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "product_events_outbox")
public class ProductEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID productId;
    private UUID variantId;
    @Enumerated(EnumType.STRING)
    private EventType eventType;
    @Column(columnDefinition = "TEXT")
    private String payload;
    @Enumerated(EnumType.STRING)
    private EventStatus status;
    private Instant createdAt;
    private Instant publishedAt;
    private Integer retryCount;
}
