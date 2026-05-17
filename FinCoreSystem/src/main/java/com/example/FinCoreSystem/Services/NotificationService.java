package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.NotificationRequestDto;
import com.example.FinCoreSystem.Entity.Notification;

import java.util.List;

public interface NotificationService {
    Notification createNotification(NotificationRequestDto dto);
    Notification getNotification(Long notificationId);
    List<Notification> getAllNotifications();
    List<Notification> getNotificationsByUser(Long userId);
    List<Notification> getNotificationsByStatus(String status);
    Notification updateStatus(Long notificationId, String status);
    void deleteNotification(Long notificationId);
}
