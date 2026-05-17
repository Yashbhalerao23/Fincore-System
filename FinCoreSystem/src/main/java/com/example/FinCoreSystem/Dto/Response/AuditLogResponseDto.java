package com.example.FinCoreSystem.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditLogResponseDto {
    private Long logId;
    private Long userId;
    private String userEmail;
    private String action;
    private String details;
    private String ipAddress;
    private LocalDateTime timestamp;
}
