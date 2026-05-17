package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.FlexTransferRequestDto;
import com.example.FinCoreSystem.Dto.Request.TransactionRequestDto;
import com.example.FinCoreSystem.Dto.Response.TransactionResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // Transfer by Account ID (existing)
    @PostMapping("/transfer")
    public TransactionResponseDto transfer(@RequestBody TransactionRequestDto dto) {
        return ResponseMapper.toTransactionResponse(transactionService.transfer(dto));
    }

    // Flex transfer — by Account ID, Email, or UPI ID (NEW)
    @PostMapping("/flex-transfer")
    public TransactionResponseDto flexTransfer(@RequestBody FlexTransferRequestDto dto) {
        return ResponseMapper.toTransactionResponse(transactionService.flexTransfer(dto));
    }

    @GetMapping("/{txnId}")
    public TransactionResponseDto getById(@PathVariable Long txnId) {
        return ResponseMapper.toTransactionResponse(transactionService.getById(txnId));
    }

    @GetMapping("/history/{accountId}")
    public List<TransactionResponseDto> getHistory(@PathVariable Long accountId) {
        return transactionService.getHistory(accountId).stream()
                .map(ResponseMapper::toTransactionResponse)
                .toList();
    }

    @GetMapping("/pending")
    public List<TransactionResponseDto> getPending() {
        return transactionService.getPendingTransactions().stream()
                .map(ResponseMapper::toTransactionResponse)
                .toList();
    }

    @PostMapping("/reverse/{txnId}")
    public String reverse(@PathVariable Long txnId) {
        transactionService.reverseTransaction(txnId);
        return "Transaction reversed successfully";
    }
}
