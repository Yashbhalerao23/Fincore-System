package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser_Id(Long userId);
    List<Notification> findByStatus(String status);
}
