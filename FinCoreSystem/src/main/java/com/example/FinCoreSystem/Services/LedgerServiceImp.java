package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.LedgerEntity;
import com.example.FinCoreSystem.Entity.TransactionEntity;
import com.example.FinCoreSystem.Enum.LegerEntryType;
import com.example.FinCoreSystem.Repository.ledgerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LedgerServiceImp implements LedgerService {
    private final ledgerRepository ledgerRepository;

    @Override
    public void createEntries(TransactionEntity transaction, AccountEntity from, AccountEntity to) {
        log.info("Creating ledger entries for transaction: {}", transaction.getTxnId());

        // DEBIT entry for sender
        LedgerEntity debit = new LedgerEntity();
        debit.setTransaction(transaction);
        debit.setAccount(from);
        debit.setEntryType(LegerEntryType.DEBIT);
        debit.setAmount(transaction.getAmount());
        debit.setBalanceAfter(from.getBalance()); // Important
        debit.setTimestamp(LocalDateTime.now());
        ledgerRepository.save(debit);

        // CREDIT entry for receiver
        LedgerEntity credit = new LedgerEntity();
        credit.setTransaction(transaction);
        credit.setAccount(to);
        credit.setEntryType(LegerEntryType.CREDIT);
        credit.setAmount(transaction.getAmount());
        credit.setBalanceAfter(to.getBalance()); // Important
        credit.setTimestamp(LocalDateTime.now());
        ledgerRepository.save(credit);
        
        log.info("Ledger entries saved successfully.");
    }

    @Override
    public List<LedgerEntity> getAccountLedger(Long accountId) {
        return ledgerRepository.findByAccount_AccountId(accountId);
    }

    @Override
    public List<LedgerEntity> getTransactionLedger(Long txnId) {
        return ledgerRepository.findByTransaction_TxnId(txnId);
    }

    @Override
    public List<LedgerEntity> getAllLedgers() {
        return ledgerRepository.findAll();
    }
}
