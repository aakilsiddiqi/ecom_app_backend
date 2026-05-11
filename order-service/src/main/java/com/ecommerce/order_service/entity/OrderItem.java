package com.ecommerce.order_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    private UUID productId;
    private UUID variantId;

    private String productName;
    private String variantSku;
    private String variantName;
    private String thumbnailUrl;

    @Column(precision = 10, scale = 2)
    private BigDecimal priceAtPurchase;

    private Integer quantity;

    @Column(precision = 10, scale = 2)
    private BigDecimal lineTotal;
}
