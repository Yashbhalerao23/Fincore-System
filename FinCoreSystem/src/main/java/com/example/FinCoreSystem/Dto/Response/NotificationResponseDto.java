package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationResponseDto {
    private Long notificationId;
    private Long userId;
    private String userEmail;
    private NotificationType type;
    private String message;
    private String status;
    private LocalDateTime createdAt;
}
