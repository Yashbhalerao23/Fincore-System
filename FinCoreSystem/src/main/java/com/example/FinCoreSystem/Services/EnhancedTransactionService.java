package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.TransferRequestDto;
import com.example.FinCoreSystem.Dto.Response.TransactionResponseDto;
import com.example.FinCoreSystem.Entity.*;
import com.example.FinCoreSystem.Enum.*;
import com.example.FinCoreSystem.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnhancedTransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final FraudRepository fraudRepository;
    private final AuditRepository auditRepository;

    private static final BigDecimal FRAUD_THRESHOLD = new BigDecimal("100000"); // 1 lakh
    private static final int RAPID_TRANSFER_LIMIT = 5; // max 5 txns in 10 minutes

    // ---- CUSTOMER / ORG_ADMIN initiates transfer ----
    @Transactional
    public TransactionResponseDto initiateTransfer(TransferRequestDto dto) {

        // Idempotency check — prevent duplicate submissions
        if (dto.getIdempotencyKey() != null) {
            Optional<TransactionEntity> existing = transactionRepository
                    .findByIdempotencyKey(dto.getIdempotencyKey());
            if (existing.isPresent()) {
                return toDto(existing.get());
            }
        }

        // Pessimistic lock on both accounts to prevent race conditions
        AccountEntity from = accountRepository.findByIdWithLock(dto.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        AccountEntity to = accountRepository.findByIdWithLock(dto.getToAccountId())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (from.getStatus() != Status.ACTIVE)
            throw new RuntimeException("Source account is not active");
        if (to.getStatus() != Status.ACTIVE)
            throw new RuntimeException("Destination account is not active");
        if (from.getBalance().compareTo(dto.getAmount()) < 0)
            throw new RuntimeException("Insufficient balance");

        TransactionEntity txn = new TransactionEntity();
        txn.setFromAccount(from);
        txn.setToAccount(to);
        txn.setAmount(dto.getAmount());
        txn.setTxnType(TransactionType.TRANSFER);
        txn.setNarration(dto.getNarration());
        txn.setIdempotencyKey(dto.getIdempotencyKey());
        txn.setCategory(dto.getCategory() != null ? dto.getCategory() : TransactionCategory.INTERNAL_TRANSFER);
        txn.setTransactionReference("TXN" + System.currentTimeMillis());

        // Org maker-checker flow
        boolean isOrgTransaction = from.getOrganization() != null;
        if (isOrgTransaction) {
            if (dto.getInitiatedByUserId() != null) {
                userRepository.findById(dto.getInitiatedByUserId())
                        .ifPresent(txn::setInitiatedBy);
            }
            txn.setMakerCheckerStatus(MakerCheckerStatus.PENDING_CHECKER);
            txn.setStatus(TransactionStatus.PENDING);
        } else {
            txn.setStatus(TransactionStatus.PROCESSING);
        }

        // Fraud detection checks
        boolean flagged = runFraudChecks(txn, from, dto.getAmount());
        txn.setFlagged(flagged);

        TransactionEntity saved = transactionRepository.save(txn);

        // Execute immediately for non-org transactions with no fraud flag
        if (!isOrgTransaction && !flagged) {
            executeTransfer(saved, from, to);
        }

        // Audit log
        logAudit(from.getUser(), "TRANSFER_INITIATED",
                "Transfer of " + dto.getAmount() + " from account " + from.getAccountId(), null);

        return toDto(saved);
    }

    // ---- CHECKER approves transaction ----
    @Transactional
    public TransactionResponseDto checkerApprove(Long txnId, Long checkerUserId) {
        TransactionEntity txn = getById(txnId);
        if (txn.getMakerCheckerStatus() != MakerCheckerStatus.PENDING_CHECKER)
            throw new RuntimeException("Transaction is not pending checker approval");

        UserEntity checker = userRepository.findById(checkerUserId)
                .orElseThrow(() -> new RuntimeException("Checker user not found"));

        txn.setCheckedBy(checker);
        txn.setCheckedAt(LocalDateTime.now());
        txn.setMakerCheckerStatus(MakerCheckerStatus.PENDING_FINANCE);
        return toDto(transactionRepository.save(txn));
    }

    // ---- CHECKER rejects transaction ----
    @Transactional
    public TransactionResponseDto checkerReject(Long txnId, Long checkerUserId, String reason) {
        TransactionEntity txn = getById(txnId);
        UserEntity checker = userRepository.findById(checkerUserId)
                .orElseThrow(() -> new RuntimeException("Checker user not found"));

        txn.setCheckedBy(checker);
        txn.setCheckedAt(LocalDateTime.now());
        txn.setMakerCheckerStatus(MakerCheckerStatus.CHECKER_REJECTED);
        txn.setStatus(TransactionStatus.FAILED);
        txn.setFlagReason(reason);
        return toDto(transactionRepository.save(txn));
    }

    // ---- FINANCE approves and executes transaction ----
    @Transactional
    public TransactionResponseDto financeApprove(Long txnId, Long financeUserId) {
        TransactionEntity txn = getById(txnId);
        if (txn.getMakerCheckerStatus() != MakerCheckerStatus.PENDING_FINANCE)
            throw new RuntimeException("Transaction is not pending finance approval");

        UserEntity finance = userRepository.findById(financeUserId)
                .orElseThrow(() -> new RuntimeException("Finance user not found"));

        AccountEntity from = accountRepository.findByIdWithLock(txn.getFromAccount().getAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        AccountEntity to = accountRepository.findByIdWithLock(txn.getToAccount().getAccountId())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (from.getBalance().compareTo(txn.getAmount()) < 0)
            throw new RuntimeException("Insufficient balance at time of execution");

        txn.setApprovedBy(finance);
        txn.setApprovedAt(LocalDateTime.now());
        txn.setMakerCheckerStatus(MakerCheckerStatus.FINANCE_APPROVED);

        executeTransfer(txn, from, to);

        logAudit(finance, "FINANCE_APPROVED",
                "Finance approved txn " + txnId + " of amount " + txn.getAmount(), null);

        return toDto(transactionRepository.save(txn));
    }

    // ---- FINANCE rejects transaction ----
    @Transactional
    public TransactionResponseDto financeReject(Long txnId, Long financeUserId, String reason) {
        TransactionEntity txn = getById(txnId);
        UserEntity finance = userRepository.findById(financeUserId)
                .orElseThrow(() -> new RuntimeException("Finance user not found"));

        txn.setApprovedBy(finance);
        txn.setApprovedAt(LocalDateTime.now());
        txn.setMakerCheckerStatus(MakerCheckerStatus.FINANCE_REJECTED);
        txn.setStatus(TransactionStatus.FAILED);
        txn.setFlagReason(reason);
        return toDto(transactionRepository.save(txn));
    }

    public List<TransactionResponseDto> getPendingCheckerApprovals() {
        return transactionRepository.findByMakerCheckerStatus(MakerCheckerStatus.PENDING_CHECKER)
                .stream().map(this::toDto).toList();
    }

    public List<TransactionResponseDto> getPendingFinanceApprovals() {
        return transactionRepository.findByMakerCheckerStatus(MakerCheckerStatus.PENDING_FINANCE)
                .stream().map(this::toDto).toList();
    }

    // ---- Internal: debit/credit and update status ----
    private void executeTransfer(TransactionEntity txn, AccountEntity from, AccountEntity to) {
        from.setBalance(from.getBalance().subtract(txn.getAmount()));
        to.setBalance(to.getBalance().add(txn.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);
        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setCompletedAt(LocalDateTime.now());
        txn.setMakerCheckerStatus(MakerCheckerStatus.EXECUTED);
        transactionRepository.save(txn);
    }

    // ---- Fraud detection ----
    private boolean runFraudChecks(TransactionEntity txn, AccountEntity from, BigDecimal amount) {
        // Check 1: amount above threshold
        if (amount.compareTo(FRAUD_THRESHOLD) > 0) {
            createFraudAlert(txn, FraudRiskLevel.HIGH, "Amount exceeds threshold of " + FRAUD_THRESHOLD);
            txn.setFlagReason("High value transaction");
            return true;
        }

        // Check 2: rapid transfers — more than 5 in last 10 minutes
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        long recentCount = transactionRepository
                .countByFromAccountAndCreatedAtAfter(from, tenMinutesAgo);
        if (recentCount >= RAPID_TRANSFER_LIMIT) {
            createFraudAlert(txn, FraudRiskLevel.MEDIUM, "Rapid transfer detected: " + recentCount + " txns in 10 min");
            txn.setFlagReason("Rapid transfer pattern");
            return true;
        }

        return false;
    }

    private void createFraudAlert(TransactionEntity txn, FraudRiskLevel level, String reason) {
        FraudLogs alert = new FraudLogs();
        alert.setTransaction(txn);
        alert.setRiskLevel(level.name());
        alert.setReason(reason);
        alert.setStatus("OPEN");
        alert.setCreatedAt(LocalDateTime.now());
        fraudRepository.save(alert);
    }

    private void logAudit(UserEntity user, String action, String details, String ip) {
        AuditLogs log = new AuditLogs();
        log.setUser(user);
        log.setAction(action);
        log.setDetails(details);
        log.setIpAddress(ip);
        log.setTimestamp(LocalDateTime.now());
        auditRepository.save(log);
    }

    private TransactionEntity getById(Long txnId) {
        return transactionRepository.findById(txnId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    private TransactionResponseDto toDto(TransactionEntity t) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setTxnId(t.getTxnId());
        dto.setFromAccountId(t.getFromAccount() != null ? t.getFromAccount().getAccountId() : null);
        dto.setToAccountId(t.getToAccount() != null ? t.getToAccount().getAccountId() : null);
        dto.setAmount(t.getAmount());
        dto.setTxnType(t.getTxnType());
        dto.setStatus(t.getStatus());
        dto.setTransactionReference(t.getTransactionReference());
        dto.setNarration(t.getNarration());
        dto.setCategory(t.getCategory());
        dto.setMakerCheckerStatus(t.getMakerCheckerStatus());
        dto.setFlagged(t.isFlagged());
        dto.setFlagReason(t.getFlagReason());
        dto.setCompletedAt(t.getCompletedAt());
        dto.setCreatedAt(t.getCreatedAt());
        return dto;
    }
}
