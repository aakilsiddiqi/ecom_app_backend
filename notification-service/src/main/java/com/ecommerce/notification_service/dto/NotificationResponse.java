package com.ecommerce.notification_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class NotificationResponse {
    private UUID id;
    private String eventType;
    private UUID referenceId;
    private UUID userId;
    private String channel;
    private String status;
    private String message;
    private Instant createdAt;
    private Instant sentAt;
}
