package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.FlexTransferRequestDto;
import com.example.FinCoreSystem.Dto.Request.TransactionRequestDto;
import com.example.FinCoreSystem.Entity.TransactionEntity;

import java.util.List;


public interface TransactionService {
    TransactionEntity transfer(TransactionRequestDto dto);
    TransactionEntity flexTransfer(FlexTransferRequestDto dto);
    List<TransactionEntity> getHistory(Long accountId);
    TransactionEntity getById(Long txnId);
    List<TransactionEntity> getPendingTransactions();
    void reverseTransaction(Long txnId);
}
