package com.ecommerce.product_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String sku; //Stock Keeping Unit
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String slug;
    private String brand;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;
    @Enumerated(EnumType.STRING)
    private ProductType type;
    private String categoryId;
    private String thumbnailURL;
    @CreationTimestamp
    private Instant createdAt;
    @UpdateTimestamp
    private Instant updatedAt;
    private UUID createdBy;
    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL)
    private List<ProductVariant> variants;
    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL)
    private List<ProductAttribute> attributes;
    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL)
    private List<ProductMedia> mediaFiles;
    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL)
    private List<ProductTag> tags;
}
