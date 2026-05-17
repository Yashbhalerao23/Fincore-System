package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
    @Table(name = "notifications")
    public class Notification {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long notificationId;

        @ManyToOne
        private UserEntity user;

        @Enumerated(EnumType.STRING)
        private NotificationType type; // EMAIL, SMS, OTP

        private String message;

        private String status;

        private LocalDateTime createdAt;
    }
