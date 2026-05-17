package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.BillPaymentRequestDto;
import com.example.FinCoreSystem.Dto.Response.BillPaymentResponseDto;
import com.example.FinCoreSystem.Services.BillPaymentService;
import com.example.FinCoreSystem.Services.provider.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/razorpay")
@RequiredArgsConstructor
public class RazorpayController {

    private final RazorpayService razorpayService;
    private final BillPaymentService billPaymentService;

    // =====================================================
    // CREATE ORDER — frontend calls before Razorpay Checkout
    // =====================================================
    @PostMapping("/create-order")
    public ResponseEntity<RazorpayService.RazorpayOrderResponse> createOrder(
            @RequestBody Map<String, Object> request) {

        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String currency   = (String) request.getOrDefault("currency", "INR");
        String receipt    = (String) request.getOrDefault("receipt", null);
        String notes      = (String) request.getOrDefault("notes", null);

        return ResponseEntity.ok(razorpayService.createOrder(amount, currency, receipt, notes));
    }

    // =====================================================
    // WALLET TOP-UP — after Razorpay payment success
    // =====================================================
    @PostMapping("/wallet/topup")
    public ResponseEntity<?> walletTopUp(@RequestBody Map<String, Object> request) {

        String orderId   = (String) request.get("razorpay_order_id");
        String paymentId = (String) request.get("razorpay_payment_id");
        String signature = (String) request.get("razorpay_signature");

        boolean signatureValid = razorpayService.verifySignature(orderId, paymentId, signature);
        if (!signatureValid) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Payment verification failed. Invalid signature."));
        }

        Long accountId    = Long.parseLong(request.get("accountId").toString());
        Long userId       = Long.parseLong(request.get("userId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        return ResponseEntity.ok(
                razorpayService.topUpWallet(accountId, userId, amount, paymentId, orderId));
    }

    // =====================================================
    // BILL PAYMENT — after Razorpay payment success
    // =====================================================
    @PostMapping("/bill/pay")
    public ResponseEntity<?> payBill(@RequestBody Map<String, Object> request) {

        String orderId   = (String) request.get("razorpay_order_id");
        String paymentId = (String) request.get("razorpay_payment_id");
        String signature = (String) request.get("razorpay_signature");

        boolean signatureValid = razorpayService.verifySignature(orderId, paymentId, signature);
        if (!signatureValid) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Payment verification failed. Invalid signature."));
        }

        BillPaymentRequestDto dto = new BillPaymentRequestDto();
        dto.setUserId(Long.parseLong(request.get("userId").toString()));
        dto.setAccountId(Long.parseLong(request.get("accountId").toString()));
        dto.setBillerId(Long.parseLong(request.get("billerId").toString()));
        dto.setConsumerNumber((String) request.get("consumerNumber"));
        dto.setBillAmount(new BigDecimal(request.get("billAmount").toString()));
        dto.setConvenienceFee(request.containsKey("convenienceFee")
                ? new BigDecimal(request.get("convenienceFee").toString())
                : new BigDecimal("5.00"));

        BillPaymentResponseDto response = billPaymentService.recordPayment(dto, paymentId);
        return ResponseEntity.ok(response);
    }

    // =====================================================
    // MOBILE RECHARGE — after Razorpay payment success
    // =====================================================
    @PostMapping("/recharge")
    public ResponseEntity<?> mobileRecharge(@RequestBody Map<String, Object> request) {

        String orderId   = (String) request.get("razorpay_order_id");
        String paymentId = (String) request.get("razorpay_payment_id");
        String signature = (String) request.get("razorpay_signature");

        boolean signatureValid = razorpayService.verifySignature(orderId, paymentId, signature);
        if (!signatureValid) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Payment verification failed. Invalid signature."));
        }

        Long accountId      = Long.parseLong(request.get("accountId").toString());
        Long userId         = Long.parseLong(request.get("userId").toString());
        BigDecimal amount   = new BigDecimal(request.get("amount").toString());
        String mobileNumber = (String) request.get("mobileNumber");
        String operator     = (String) request.getOrDefault("operator", "Unknown");

        RazorpayService.WalletTopUpResponse response =
                razorpayService.topUpWallet(accountId, userId, amount.negate(), paymentId, orderId);

        return ResponseEntity.ok(Map.of(
                "message",           "Recharge successful",
                "mobileNumber",      mobileNumber,
                "operator",          operator,
                "amount",            amount,
                "razorpayPaymentId", paymentId,
                "txnId",             response.txnId()
        ));
    }
}
