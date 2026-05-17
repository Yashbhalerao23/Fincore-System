package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.TransferRequestDto;
import com.example.FinCoreSystem.Dto.Response.TransactionResponseDto;
import com.example.FinCoreSystem.Services.EnhancedTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class EnhancedTransactionController {

    private final EnhancedTransactionService enhancedTransactionService;

    // Initiate transfer (customer or org maker)
    @PostMapping
    public TransactionResponseDto initiate(@RequestBody TransferRequestDto dto) {
        return enhancedTransactionService.initiateTransfer(dto);
    }

    // CHECKER approves
    @PutMapping("/{txnId}/checker/approve")
    public TransactionResponseDto checkerApprove(@PathVariable Long txnId,
                                                  @RequestParam Long checkerUserId) {
        return enhancedTransactionService.checkerApprove(txnId, checkerUserId);
    }

    // CHECKER rejects
    @PutMapping("/{txnId}/checker/reject")
    public TransactionResponseDto checkerReject(@PathVariable Long txnId,
                                                 @RequestParam Long checkerUserId,
                                                 @RequestParam String reason) {
        return enhancedTransactionService.checkerReject(txnId, checkerUserId, reason);
    }

    // FINANCE approves and executes
    @PutMapping("/{txnId}/finance/approve")
    public TransactionResponseDto financeApprove(@PathVariable Long txnId,
                                                  @RequestParam Long financeUserId) {
        return enhancedTransactionService.financeApprove(txnId, financeUserId);
    }

    // FINANCE rejects
    @PutMapping("/{txnId}/finance/reject")
    public TransactionResponseDto financeReject(@PathVariable Long txnId,
                                                 @RequestParam Long financeUserId,
                                                 @RequestParam String reason) {
        return enhancedTransactionService.financeReject(txnId, financeUserId, reason);
    }

    // CHECKER — get all pending checker approvals
    @GetMapping("/pending/checker")
    public List<TransactionResponseDto> pendingChecker() {
        return enhancedTransactionService.getPendingCheckerApprovals();
    }

    // FINANCE — get all pending finance approvals
    @GetMapping("/pending/finance")
    public List<TransactionResponseDto> pendingFinance() {
        return enhancedTransactionService.getPendingFinanceApprovals();
    }
}
