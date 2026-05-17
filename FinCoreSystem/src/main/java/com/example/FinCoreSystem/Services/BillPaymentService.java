package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.BillPaymentRequestDto;
import com.example.FinCoreSystem.Dto.Response.BillPaymentResponseDto;
import com.example.FinCoreSystem.Entity.*;
import com.example.FinCoreSystem.Enum.*;
import com.example.FinCoreSystem.Repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillPaymentService {

    private final BillPaymentRepository billPaymentRepository;
    private final BillerRepository billerRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final ExternalTransactionRepository externalTransactionRepository;
    private final AuditRepository auditRepository;

    // Simulated bill amounts per category — realistic Indian values
    private static final Map<BillCategory, BigDecimal> SIMULATED_AMOUNTS = Map.of(
            BillCategory.ELECTRICITY,     new BigDecimal("1250.00"),
            BillCategory.WATER,           new BigDecimal("350.00"),
            BillCategory.GAS,             new BigDecimal("800.00"),
            BillCategory.MOBILE_RECHARGE, new BigDecimal("299.00"),
            BillCategory.BROADBAND,       new BigDecimal("999.00"),
            BillCategory.DTH,             new BigDecimal("399.00")
    );

    // =====================================================
    // STEP 1: FETCH BILL — fully simulated
    // Returns realistic bill amount based on biller category
    // Frontend shows this to user before opening Razorpay
    // =====================================================
    public BillPaymentResponseDto fetchBill(Long billerId, String consumerNumber) {
        BillerEntity biller = billerRepository.findById(billerId)
                .orElseThrow(() -> new RuntimeException("Biller not found"));

        BigDecimal billAmount = SIMULATED_AMOUNTS.getOrDefault(
                biller.getCategory(), new BigDecimal("500.00"));

        BillPaymentResponseDto dto = new BillPaymentResponseDto();
        dto.setBillerName(biller.getBillerName());
        dto.setBillerCategory(biller.getCategory().name());
        dto.setConsumerNumber(consumerNumber);
        dto.setBillAmount(billAmount);
        dto.setConvenienceFee(new BigDecimal("5.00"));
        dto.setStatus(TransactionStatus.PENDING);

        log.info("Bill fetched (simulated): biller={} category={} amount={}",
                biller.getBillerName(), biller.getCategory(), billAmount);

        return dto;
    }

    // =====================================================
    // STEP 2: RECORD PAYMENT after Razorpay success
    // Debits internal account and records the transaction
    // =====================================================
    @Transactional
    public BillPaymentResponseDto recordPayment(BillPaymentRequestDto dto, String razorpayPaymentId) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AccountEntity account = accountRepository.findByIdWithLock(dto.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BillerEntity biller = billerRepository.findById(dto.getBillerId())
                .orElseThrow(() -> new RuntimeException("Biller not found"));

        BigDecimal convenience = dto.getConvenienceFee() != null ? dto.getConvenienceFee() : BigDecimal.ZERO;
        BigDecimal total = dto.getBillAmount().add(convenience);

        if (account.getBalance().compareTo(total) < 0)
            throw new RuntimeException("Insufficient balance");

        // Debit internal account
        account.setBalance(account.getBalance().subtract(total));
        accountRepository.save(account);

        // Create internal transaction
        TransactionEntity txn = new TransactionEntity();
        txn.setFromAccount(account);
        txn.setAmount(total);
        txn.setTxnType(TransactionType.PAYMENT);
        txn.setCategory(TransactionCategory.BILL_PAYMENT);
        txn.setNarration("Bill payment: " + biller.getBillerName() + " | " + dto.getConsumerNumber());
        txn.setTransactionReference("BILL" + System.currentTimeMillis());
        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setInitiatedBy(user);
        txn.setCompletedAt(LocalDateTime.now());
        TransactionEntity savedTxn = transactionRepository.save(txn);

        // Store Razorpay reference
        ExternalTransactionEntity extTxn = new ExternalTransactionEntity();
        extTxn.setTransaction(savedTxn);
        extTxn.setProvider(ExternalProvider.RAZORPAY);
        extTxn.setExternalTxnId(razorpayPaymentId);
        extTxn.setProviderReferenceId(savedTxn.getTransactionReference());
        extTxn.setResponsePayload("{\"razorpay_payment_id\":\"" + razorpayPaymentId + "\"}");
        extTxn.setStatus(TransactionStatus.SUCCESS);
        externalTransactionRepository.save(extTxn);

        // Create bill payment record
        BillPaymentEntity billPayment = new BillPaymentEntity();
        billPayment.setUser(user);
        billPayment.setDebitAccount(account);
        billPayment.setBiller(biller);
        billPayment.setTransaction(savedTxn);
        billPayment.setConsumerNumber(dto.getConsumerNumber());
        billPayment.setBillAmount(dto.getBillAmount());
        billPayment.setConvenienceFee(convenience);
        billPayment.setTotalAmount(total);
        billPayment.setProviderReceiptId(razorpayPaymentId);
        billPayment.setStatus(TransactionStatus.SUCCESS);
        billPayment.setPaidAt(LocalDateTime.now());
        BillPaymentEntity saved = billPaymentRepository.save(billPayment);

        // Audit log
        AuditLogs auditLog = new AuditLogs();
        auditLog.setUser(user);
        auditLog.setAction("BILL_PAYMENT");
        auditLog.setDetails("Paid " + total + " to " + biller.getBillerName()
                + " | consumer: " + dto.getConsumerNumber()
                + " | razorpay: " + razorpayPaymentId);
        auditLog.setTimestamp(LocalDateTime.now());
        auditRepository.save(auditLog);

        return toDto(saved);
    }

    public List<BillPaymentResponseDto> getByUser(Long userId) {
        return billPaymentRepository.findByUser_Id(userId).stream().map(this::toDto).toList();
    }

    public BillPaymentResponseDto getById(Long id) {
        return toDto(billPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill payment not found")));
    }

    public List<BillerEntity> getBillersByCategory(BillCategory category) {
        return billerRepository.findByCategoryAndStatus(category, Status.ACTIVE);
    }

    public List<BillerEntity> getAllBillers() {
        return billerRepository.findAll();
    }

    private BillPaymentResponseDto toDto(BillPaymentEntity e) {
        BillPaymentResponseDto dto = new BillPaymentResponseDto();
        dto.setId(e.getId());
        dto.setUserId(e.getUser().getId());
        dto.setUserEmail(e.getUser().getEmail());
        dto.setAccountId(e.getDebitAccount().getAccountId());
        dto.setBillerName(e.getBiller().getBillerName());
        dto.setBillerCategory(e.getBiller().getCategory().name());
        dto.setConsumerNumber(e.getConsumerNumber());
        dto.setBillAmount(e.getBillAmount());
        dto.setConvenienceFee(e.getConvenienceFee());
        dto.setTotalAmount(e.getTotalAmount());
        dto.setProviderReceiptId(e.getProviderReceiptId());
        dto.setStatus(e.getStatus());
        dto.setCreatedAt(e.getCreatedAt());
        dto.setPaidAt(e.getPaidAt());
        return dto;
    }
}
