package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.FraudLogRequestDto;
import com.example.FinCoreSystem.Entity.FraudLogs;
import com.example.FinCoreSystem.Entity.TransactionEntity;
import com.example.FinCoreSystem.Repository.FraudRepository;
import com.example.FinCoreSystem.Repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FraudLogServiceImpl implements FraudLogService {

    private final FraudRepository fraudRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public FraudLogs createFraudLog(FraudLogRequestDto dto) {
        TransactionEntity transaction = transactionRepository.findById(dto.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        FraudLogs fraud = new FraudLogs();
        fraud.setTransaction(transaction);
        fraud.setRiskLevel(dto.getRiskLevel());
        fraud.setReason(dto.getReason());
        fraud.setStatus(dto.getStatus() == null ? "OPEN" : dto.getStatus());
        fraud.setCreatedAt(LocalDateTime.now());
        return fraudRepository.save(fraud);
    }

    @Override
    public FraudLogs getFraudLog(Long alertId) {
        return fraudRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Fraud alert not found"));
    }

    @Override
    public List<FraudLogs> getAllFraudLogs() {
        return fraudRepository.findAll();
    }

    @Override
    public List<FraudLogs> getFraudLogsByTransaction(Long txnId) {
        return fraudRepository.findByTransaction_TxnId(txnId);
    }

    @Override
    public List<FraudLogs> getFraudLogsByStatus(String status) {
        return fraudRepository.findByStatus(status);
    }

    @Override
    public FraudLogs updateStatus(Long alertId, String status) {
        FraudLogs fraud = getFraudLog(alertId);
        fraud.setStatus(status);
        return fraudRepository.save(fraud);
    }

    @Override
    public void deleteFraudLog(Long alertId) {
        fraudRepository.delete(getFraudLog(alertId));
    }
}
