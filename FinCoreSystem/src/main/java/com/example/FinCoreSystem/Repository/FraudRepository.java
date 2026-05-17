package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.FraudLogs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudRepository extends JpaRepository<FraudLogs,Long> {
    List<FraudLogs> findByTransaction_TxnId(Long txnId);
    List<FraudLogs> findByStatus(String status);
}
