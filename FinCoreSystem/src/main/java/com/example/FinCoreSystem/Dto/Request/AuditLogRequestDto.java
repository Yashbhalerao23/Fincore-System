package com.example.FinCoreSystem.Dto.Request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditLogRequestDto {
    private Long userId;
    private String action;
    private String details;
    private String ipAddress;
}
