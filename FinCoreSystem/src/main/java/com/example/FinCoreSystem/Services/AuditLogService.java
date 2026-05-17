package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.AuditLogRequestDto;
import com.example.FinCoreSystem.Entity.AuditLogs;

import java.util.List;

public interface AuditLogService {
    AuditLogs createAuditLog(AuditLogRequestDto dto);
    AuditLogs getAuditLog(Long logId);
    List<AuditLogs> getAllAuditLogs();
    List<AuditLogs> getAuditLogsByUser(Long userId);
    void deleteAuditLog(Long logId);
}
