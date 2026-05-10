package com.ecommerce.product_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "product_media")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
    private UUID variantId;
    @Enumerated(EnumType.STRING)
    private MediaTypes mediaType;
    private String url;
    private String altText;
    private Integer displayOrder;
    private Boolean isPrimary;

}
