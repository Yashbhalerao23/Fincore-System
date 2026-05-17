package com.example.FinCoreSystem.Services.provider;

import com.example.FinCoreSystem.Entity.*;
import com.example.FinCoreSystem.Enum.*;
import com.example.FinCoreSystem.Repository.*;
import com.example.FinCoreSystem.Services.LedgerService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
public class RazorpayService {

    private static final Logger logger = LoggerFactory.getLogger(RazorpayService.class);

    private final RazorpayClient razorpayClient;
    private final String keySecret;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ExternalTransactionRepository externalTransactionRepository;
    private final UserRepository userRepository;
    private final AuditRepository auditRepository;
    private final LedgerService ledgerService;

    public RazorpayService(
            @Value("${razorpay.key-id}") String keyId,
            @Value("${razorpay.key-secret}") String keySecret,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            ExternalTransactionRepository externalTransactionRepository,
            UserRepository userRepository,
            AuditRepository auditRepository,
            LedgerService ledgerService) throws RazorpayException {
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
        this.keySecret = keySecret;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.externalTransactionRepository = externalTransactionRepository;
        this.userRepository = userRepository;
        this.auditRepository = auditRepository;
        this.ledgerService = ledgerService;
    }

    // =====================================================
    // CREATE RAZORPAY ORDER
    // =====================================================
    public RazorpayOrderResponse createOrder(BigDecimal amountInRupees, String currency,
                                              String receipt, String notes) {
        try {
            JSONObject options = new JSONObject();
            options.put("amount", amountInRupees.multiply(new BigDecimal("100")).longValue());
            options.put("currency", currency != null ? currency : "INR");
            options.put("receipt", receipt != null ? receipt : "RCP" + System.currentTimeMillis());
            if (notes != null) options.put("notes", new JSONObject().put("description", notes));

            Order order = razorpayClient.orders.create(options);
            String orderId = order.get("id").toString();

            logger.info("Razorpay order created: {}", orderId);

            return new RazorpayOrderResponse(
                    orderId,
                    order.get("amount").toString(),
                    order.get("currency").toString(),
                    order.get("receipt").toString(),
                    "created"
            );
        } catch (RazorpayException e) {
            logger.error("Razorpay order creation failed: {}", e.getMessage());
            throw new RuntimeException("Failed to create payment order: " + e.getMessage());
        }
    }

    // =====================================================
    // VERIFY RAZORPAY SIGNATURE
    // =====================================================
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes());
            String generated = HexFormat.of().formatHex(hash);
            boolean signatureValid = generated.equals(signature);
            if (!signatureValid) {
                logger.warn("Razorpay signature mismatch for order: {}", orderId);
            }
            return signatureValid;
        } catch (Exception e) {
            logger.error("Signature verification error: {}", e.getMessage());
            return false;
        }
    }

    // =====================================================
    // WALLET TOP-UP (Deposit Real Money)
    // =====================================================
    @Transactional
    public WalletTopUpResponse topUpWallet(Long accountId, Long userId,
                                            BigDecimal amount, String razorpayPaymentId,
                                            String razorpayOrderId) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update Account Balance
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        // 1. Create Internal Transaction record
        TransactionEntity txn = new TransactionEntity();
        txn.setToAccount(account);
        txn.setAmount(amount);
        txn.setTxnType(TransactionType.DEPOSIT);
        txn.setCategory(TransactionCategory.DEPOSIT);
        txn.setNarration("Wallet top-up via Razorpay");
        txn.setTransactionReference("WALLETUP" + System.currentTimeMillis());
        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setInitiatedBy(user);
        txn.setCompletedAt(LocalDateTime.now());
        TransactionEntity savedTxn = transactionRepository.save(txn);

        // 2. Create External Transaction (Provider Layer)
        ExternalTransactionEntity extTxn = new ExternalTransactionEntity();
        extTxn.setTransaction(savedTxn);
        extTxn.setProvider(ExternalProvider.RAZORPAY);
        extTxn.setExternalTxnId(razorpayPaymentId);
        extTxn.setProviderReferenceId(razorpayOrderId);
        extTxn.setResponsePayload("{\"razorpay_payment_id\":\"" + razorpayPaymentId
                + "\",\"razorpay_order_id\":\"" + razorpayOrderId + "\"}");
        extTxn.setStatus(TransactionStatus.SUCCESS);
        externalTransactionRepository.save(extTxn);

        // 3. Update Ledger (Fix: Now appearing in UI)
        // Since this is a deposit, we create a CREDIT entry for the user. 
        // We pass the same account as 'from' and 'to' because it's an external deposit.
        ledgerService.createEntries(savedTxn, account, account);

        // 4. Audit Log
        AuditLogs auditLog = new AuditLogs();
        auditLog.setUser(user);
        auditLog.setAction("WALLET_TOPUP");
        auditLog.setDetails("Topped up " + amount + " via Razorpay | payment: " + razorpayPaymentId);
        auditLog.setTimestamp(LocalDateTime.now());
        auditRepository.save(auditLog);

        logger.info("Wallet top-up success: account={} amount={} payment={}", accountId, amount, razorpayPaymentId);

        return new WalletTopUpResponse(
                savedTxn.getTxnId(),
                account.getAccountId(),
                account.getBalance(),
                amount,
                razorpayPaymentId,
                "Wallet topped up successfully"
        );
    }

    public record RazorpayOrderResponse(
            String orderId,
            String amount,
            String currency,
            String receipt,
            String status
    ) {}

    public record WalletTopUpResponse(
            Long txnId,
            Long accountId,
            BigDecimal newBalance,
            BigDecimal amountAdded,
            String razorpayPaymentId,
            String message
    ) {}
}
