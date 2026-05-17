package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.FraudLogRequestDto;
import com.example.FinCoreSystem.Entity.FraudLogs;

import java.util.List;

public interface FraudLogService {
    FraudLogs createFraudLog(FraudLogRequestDto dto);
    FraudLogs getFraudLog(Long alertId);
    List<FraudLogs> getAllFraudLogs();
    List<FraudLogs> getFraudLogsByTransaction(Long txnId);
    List<FraudLogs> getFraudLogsByStatus(String status);
    FraudLogs updateStatus(Long alertId, String status);
    void deleteFraudLog(Long alertId);
}
