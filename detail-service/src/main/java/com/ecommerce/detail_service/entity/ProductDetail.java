package com.ecommerce.detail_service.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "product_details")
public class ProductDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID productId;
    private UUID variantId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String specsJson;

    @Column(columnDefinition = "TEXT")
    private String highlightsJson;

    @Column(columnDefinition = "TEXT")
    private String whatsInTheBoxJson;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Transient
    private static final ObjectMapper mapper = new ObjectMapper();

    @Transient
    public Map<String, Object> getSpecs() {
        if (specsJson == null || specsJson.isEmpty()) return new HashMap<>();
        try {
            return mapper.readValue(specsJson, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }

    @Transient
    public void setSpecs(Map<String, Object> specs) {
        try {
            this.specsJson = mapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            this.specsJson = "{}";
        }
    }

    @Transient
    public List<String> getHighlights() {
        if (highlightsJson == null || highlightsJson.isEmpty()) return new ArrayList<>();
        try {
            return mapper.readValue(highlightsJson, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    @Transient
    public void setHighlights(List<String> highlights) {
        try {
            this.highlightsJson = mapper.writeValueAsString(highlights);
        } catch (JsonProcessingException e) {
            this.highlightsJson = "[]";
        }
    }

    @Transient
    public List<String> getWhatsInTheBox() {
        if (whatsInTheBoxJson == null || whatsInTheBoxJson.isEmpty()) return new ArrayList<>();
        try {
            return mapper.readValue(whatsInTheBoxJson, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    @Transient
    public void setWhatsInTheBox(List<String> whatsInTheBox) {
        try {
            this.whatsInTheBoxJson = mapper.writeValueAsString(whatsInTheBox);
        } catch (JsonProcessingException e) {
            this.whatsInTheBoxJson = "[]";
        }
    }
}
