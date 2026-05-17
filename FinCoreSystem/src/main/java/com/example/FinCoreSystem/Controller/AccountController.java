package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.AccountDto;
import com.example.FinCoreSystem.Dto.Response.AccountResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {


    private final AccountService accountService;

    // CREATE ACCOUNT
    @PostMapping("/create")
    public AccountResponseDto createAccount(@RequestBody AccountDto dto) {
        return ResponseMapper.toAccountResponse(accountService.createAccount(dto));
    }

    // GET ACCOUNT BY ID
    @GetMapping("/{accountId}")
    public AccountResponseDto getAccount(@PathVariable Long accountId) {
        return ResponseMapper.toAccountResponse(accountService.getAccountById(accountId));
    }

    // GET ACCOUNTS BY USER
    @GetMapping("/user/{userId}")
    public List<AccountResponseDto> getByUser(@PathVariable Long userId) {
        return accountService.getAccountsByUser(userId).stream()
                .map(ResponseMapper::toAccountResponse)
                .toList();
    }

    // GET ALL ACCOUNTS
    @GetMapping
    public List<AccountResponseDto> getAll() {
        return accountService.getAllAccounts().stream()
                .map(ResponseMapper::toAccountResponse)
                .toList();
    }

    // BLOCK ACCOUNT
    @PutMapping("/{accountId}/block")
    public String block(@PathVariable Long accountId) {
        accountService.blockAccount(accountId);
        return "Account blocked successfully";
    }

    // ACTIVATE ACCOUNT
    @PutMapping("/{accountId}/activate")
    public String activate(@PathVariable Long accountId) {
        accountService.activateAccount(accountId);
        return "Account activated successfully";
    }

    // DELETE ACCOUNT
    @DeleteMapping("/{accountId}")
    public String delete(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return "Account deleted successfully";
    }

}

