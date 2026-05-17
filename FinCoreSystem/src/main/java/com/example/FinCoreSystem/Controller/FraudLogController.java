package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.FraudLogRequestDto;
import com.example.FinCoreSystem.Dto.Response.FraudLogResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.FraudLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fraud-alerts")
@RequiredArgsConstructor
public class FraudLogController {

    private final FraudLogService fraudLogService;

    @PostMapping
    public FraudLogResponseDto create(@RequestBody FraudLogRequestDto dto) {
        return ResponseMapper.toFraudLogResponse(fraudLogService.createFraudLog(dto));
    }

    @GetMapping("/{alertId}")
    public FraudLogResponseDto getById(@PathVariable Long alertId) {
        return ResponseMapper.toFraudLogResponse(fraudLogService.getFraudLog(alertId));
    }

    @GetMapping
    public List<FraudLogResponseDto> getAll() {
        return fraudLogService.getAllFraudLogs().stream()
                .map(ResponseMapper::toFraudLogResponse)
                .toList();
    }

    @GetMapping("/transaction/{txnId}")
    public List<FraudLogResponseDto> getByTransaction(@PathVariable Long txnId) {
        return fraudLogService.getFraudLogsByTransaction(txnId).stream()
                .map(ResponseMapper::toFraudLogResponse)
                .toList();
    }

    @GetMapping("/status/{status}")
    public List<FraudLogResponseDto> getByStatus(@PathVariable String status) {
        return fraudLogService.getFraudLogsByStatus(status).stream()
                .map(ResponseMapper::toFraudLogResponse)
                .toList();
    }

    @PutMapping("/{alertId}/status")
    public FraudLogResponseDto updateStatus(@PathVariable Long alertId, @RequestParam String status) {
        return ResponseMapper.toFraudLogResponse(fraudLogService.updateStatus(alertId, status));
    }

    @DeleteMapping("/{alertId}")
    public String delete(@PathVariable Long alertId) {
        fraudLogService.deleteFraudLog(alertId);
        return "Fraud alert deleted successfully";
    }
}
