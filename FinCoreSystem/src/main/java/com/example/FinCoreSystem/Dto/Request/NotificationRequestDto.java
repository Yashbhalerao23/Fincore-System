package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.NotificationType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequestDto {
    private Long userId;
    private NotificationType type;
    private String message;
    private String status;
}
