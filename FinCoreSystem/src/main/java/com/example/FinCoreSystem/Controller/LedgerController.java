package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Response.LedgerResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ledger")
@RequiredArgsConstructor
public class LedgerController {


    private final LedgerService ledgerService;



    // GET LEDGER BY ACCOUNT
    @GetMapping("/account/{accountId}")
    public List<LedgerResponseDto> getByAccount(@PathVariable Long accountId) {
        return ledgerService.getAccountLedger(accountId).stream()
                .map(ResponseMapper::toLedgerResponse)
                .toList();
    }

    // GET LEDGER BY TRANSACTION
    @GetMapping("/transaction/{txnId}")
    public List<LedgerResponseDto> getByTransaction(@PathVariable Long txnId) {
        return ledgerService.getTransactionLedger(txnId).stream()
                .map(ResponseMapper::toLedgerResponse)
                .toList();
    }

    // GET ALL LEDGERS
    @GetMapping("all")
    public List<LedgerResponseDto> getAll() {
        return ledgerService.getAllLedgers().stream()
                .map(ResponseMapper::toLedgerResponse)
                .toList();
    }


}
