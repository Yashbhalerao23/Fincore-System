package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.LedgerEntity;
import com.example.FinCoreSystem.Entity.TransactionEntity;

import java.util.List;

public interface LedgerService {

    void createEntries(
            TransactionEntity transaction,
            AccountEntity from,
            AccountEntity to
    );
    List<LedgerEntity> getAccountLedger(Long accountId);
    List<LedgerEntity> getTransactionLedger(Long txnId);

    List<LedgerEntity> getAllLedgers() ;
}
