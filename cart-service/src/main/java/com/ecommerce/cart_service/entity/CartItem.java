package com.ecommerce.cart_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    private UUID productId;
    private UUID variantId;

    private String productName;
    private String variantName;
    private String variantSku;
    private String thumbnailUrl;

    @Column(precision = 10, scale = 2)
    private BigDecimal unitPrice;

    private String currency;

    private Integer quantity;

    @Column(precision = 10, scale = 2)
    private BigDecimal lineTotal;

    @CreationTimestamp
    private Instant addedAt;
}
