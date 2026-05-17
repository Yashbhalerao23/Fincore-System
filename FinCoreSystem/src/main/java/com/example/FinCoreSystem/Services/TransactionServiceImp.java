package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import com.example.FinCoreSystem.Dto.Request.FlexTransferRequestDto;
import com.example.FinCoreSystem.Dto.Request.TransactionRequestDto;
import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.TransactionEntity;
import com.example.FinCoreSystem.Enum.TransactionCategory;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import com.example.FinCoreSystem.Enum.TransactionType;
import com.example.FinCoreSystem.Kafka.Producer.TransactionProducer;
import com.example.FinCoreSystem.Mapper.TransactionEventMapper;
import com.example.FinCoreSystem.Repository.AccountRepository;
import com.example.FinCoreSystem.Repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImp implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionProducer producer;
    private final LedgerService ledgerService;

    @Override
    @Transactional
    public TransactionEntity transfer(TransactionRequestDto dto) {
        AccountEntity from = accountRepository.findById(dto.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        AccountEntity to = accountRepository.findById(dto.getToAccountId())
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        return executeTransfer(from, to, dto.getAmount(), "Transfer", null);
    }

    @Override
    @Transactional
    public TransactionEntity flexTransfer(FlexTransferRequestDto dto) {
        AccountEntity from = accountRepository.findById(dto.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        AccountEntity to = null;

        // 1. Try search by UPI ID
        if (dto.getToUpiId() != null && !dto.getToUpiId().isBlank()) {
            to = accountRepository.findByUpiId(dto.getToUpiId()).orElse(null);
        }

        // 2. Try search by Account Number (if UPI not found or not provided)
        if (to == null && dto.getToAccountId() != null) {
            // Using toAccountId as a string-based Account Number search
            to = accountRepository.findByAccountNumber(dto.getToAccountId().toString()).orElse(null);
        }

        // 3. Try search by Email (if still not found)
        if (to == null && dto.getToEmail() != null && !dto.getToEmail().isBlank()) {
            List<AccountEntity> accounts = accountRepository.findActiveByUserEmail(dto.getToEmail());
            if (!accounts.isEmpty()) to = accounts.get(0);
        }

        if (to == null) {
            throw new RuntimeException("Recipient not found. Check UPI ID, Account Number, or Email.");
        }

        if (from.getAccountId().equals(to.getAccountId()))
            throw new RuntimeException("Cannot transfer to the same account.");

        return executeTransfer(from, to, dto.getAmount(),
                dto.getNarration() != null ? dto.getNarration() : "Flex Transfer",
                dto.getIdempotencyKey());
    }

    private TransactionEntity executeTransfer(AccountEntity from, AccountEntity to,
                                               java.math.BigDecimal amount,
                                               String narration, String idempotencyKey) {
        if (idempotencyKey != null) {
            transactionRepository.findByIdempotencyKey(idempotencyKey)
                    .ifPresent(existing -> { throw new RuntimeException("Duplicate transaction. TxnId: " + existing.getTxnId()); });
        }

        TransactionEntity txn = new TransactionEntity();
        txn.setFromAccount(from);
        txn.setToAccount(to);
        txn.setAmount(amount);
        txn.setTxnType(TransactionType.TRANSFER);
        txn.setCategory(TransactionCategory.INTERNAL_TRANSFER);
        txn.setNarration(narration);
        txn.setIdempotencyKey(idempotencyKey);
        txn.setTransactionReference("TXN" + System.currentTimeMillis());
        txn.setStatus(TransactionStatus.PROCESSING);

        TransactionEntity savedTxn = transactionRepository.save(txn);

        try {
            if (from.getBalance().compareTo(amount) < 0) {
                savedTxn.setStatus(TransactionStatus.FAILED);
                transactionRepository.save(savedTxn);
                throw new RuntimeException("Insufficient balance.");
            }

            from.setBalance(from.getBalance().subtract(amount));
            to.setBalance(to.getBalance().add(amount));
            accountRepository.save(from);
            accountRepository.save(to);

            savedTxn.setStatus(TransactionStatus.SUCCESS);
            savedTxn.setCompletedAt(java.time.LocalDateTime.now());
            transactionRepository.save(savedTxn);

            ledgerService.createEntries(savedTxn, from, to);

            TransactionEventDto event = TransactionEventMapper.toDto(savedTxn);
            producer.sendTransactionEvent(event);

            return savedTxn;

        } catch (Exception e) {
            savedTxn.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(savedTxn);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<TransactionEntity> getHistory(Long accountId) {
        return transactionRepository.findByFromAccount_AccountIdOrToAccount_AccountId(accountId, accountId);
    }

    @Override
    public TransactionEntity getById(Long txnId) {
        return transactionRepository.findById(txnId).orElseThrow(() -> new RuntimeException("Not found"));
    }

    @Override
    public List<TransactionEntity> getPendingTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.PENDING);
    }

    @Override
    @Transactional
    public void reverseTransaction(Long txnId) {
        TransactionEntity txn = transactionRepository.findById(txnId).orElseThrow(() -> new RuntimeException("Not found"));
        if (txn.getStatus() == TransactionStatus.REVERSED) throw new RuntimeException("Already reversed");

        AccountEntity sender = txn.getFromAccount();
        AccountEntity receiver = txn.getToAccount();

        receiver.setBalance(receiver.getBalance().subtract(txn.getAmount()));
        sender.setBalance(sender.getBalance().add(txn.getAmount()));
        accountRepository.save(sender);
        accountRepository.save(receiver);

        txn.setStatus(TransactionStatus.REVERSED);
        transactionRepository.save(txn);
    }
}
