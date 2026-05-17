package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.AuditLogRequestDto;
import com.example.FinCoreSystem.Dto.Response.AuditLogResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @PostMapping
    public AuditLogResponseDto create(@RequestBody AuditLogRequestDto dto) {
        return ResponseMapper.toAuditLogResponse(auditLogService.createAuditLog(dto));
    }

    @GetMapping("/{logId}")
    public AuditLogResponseDto getById(@PathVariable Long logId) {
        return ResponseMapper.toAuditLogResponse(auditLogService.getAuditLog(logId));
    }

    @GetMapping
    public List<AuditLogResponseDto> getAll() {
        return auditLogService.getAllAuditLogs().stream()
                .map(ResponseMapper::toAuditLogResponse)
                .toList();
    }

    @GetMapping("/user/{userId}")
    public List<AuditLogResponseDto> getByUser(@PathVariable Long userId) {
        return auditLogService.getAuditLogsByUser(userId).stream()
                .map(ResponseMapper::toAuditLogResponse)
                .toList();
    }

    @DeleteMapping("/{logId}")
    public String delete(@PathVariable Long logId) {
        auditLogService.deleteAuditLog(logId);
        return "Audit log deleted successfully";
    }
}
