package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.NotificationRequestDto;
import com.example.FinCoreSystem.Entity.Notification;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Repository.NotificationRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public Notification createNotification(NotificationRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(dto.getType());
        notification.setMessage(dto.getMessage());
        notification.setStatus(dto.getStatus() == null ? "PENDING" : dto.getStatus());
        notification.setCreatedAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    @Override
    public Notification getNotification(Long notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUser_Id(userId);
    }

    @Override
    public List<Notification> getNotificationsByStatus(String status) {
        return notificationRepository.findByStatus(status);
    }

    @Override
    public Notification updateStatus(Long notificationId, String status) {
        Notification notification = getNotification(notificationId);
        notification.setStatus(status);
        return notificationRepository.save(notification);
    }

    @Override
    public void deleteNotification(Long notificationId) {
        notificationRepository.delete(getNotification(notificationId));
    }
}
