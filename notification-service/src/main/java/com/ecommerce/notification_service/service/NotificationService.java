package com.ecommerce.notification_service.service;

import com.ecommerce.notification_service.dto.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    List<NotificationResponse> getNotificationsByUserId(UUID userId);
    List<NotificationResponse> getNotificationsByStatus(String status);
    List<NotificationResponse> getNotificationsByEventType(String eventType);
}
