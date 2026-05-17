package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.LedgerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ledgerRepository extends JpaRepository<LedgerEntity,Long> {
    List<LedgerEntity> findByAccount_AccountId(Long accountId);

    List<LedgerEntity> findByTransaction_TxnId(Long txnId);
}
