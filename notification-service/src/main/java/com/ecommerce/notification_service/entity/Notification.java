package com.ecommerce.notification_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String eventType;
    private UUID referenceId;
    private UUID userId;

    private String channel;
    private String status;

    @Column(columnDefinition = "TEXT")
    private String message;

    @CreationTimestamp
    private Instant createdAt;

    private Instant sentAt;
}
