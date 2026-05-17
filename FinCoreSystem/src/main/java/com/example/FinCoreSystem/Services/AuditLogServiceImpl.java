package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.AuditLogRequestDto;
import com.example.FinCoreSystem.Entity.AuditLogs;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Repository.AuditRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditRepository auditRepository;
    private final UserRepository userRepository;

    @Override
    public AuditLogs createAuditLog(AuditLogRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AuditLogs audit = new AuditLogs();
        audit.setUser(user);
        audit.setAction(dto.getAction());
        audit.setDetails(dto.getDetails());
        audit.setIpAddress(dto.getIpAddress());
        audit.setTimestamp(LocalDateTime.now());
        return auditRepository.save(audit);
    }

    @Override
    public AuditLogs getAuditLog(Long logId) {
        return auditRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Audit log not found"));
    }

    @Override
    public List<AuditLogs> getAllAuditLogs() {
        return auditRepository.findAll();
    }

    @Override
    public List<AuditLogs> getAuditLogsByUser(Long userId) {
        return auditRepository.findByUser_Id(userId);
    }

    @Override
    public void deleteAuditLog(Long logId) {
        auditRepository.delete(getAuditLog(logId));
    }
}
