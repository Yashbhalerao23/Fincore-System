package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.AccountDto;
import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Repository.AccountRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountServiceImp implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Override
    public AccountEntity createAccount(AccountDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AccountEntity account = new AccountEntity();
        account.setUser(user);
        account.setAccountType(dto.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(Status.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        
        // Generate Unique Account Number
        account.setAccountNumber("1000" + String.format("%08d", new Random().nextInt(100000000)));
        
        // Generate UPI ID: firstname@fincore
        account.setUpiId(user.getFirstname().toLowerCase() + "@fincore");

        return accountRepository.save(account);
    }

    @Override
    public AccountEntity getAccountById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Override
    public List<AccountEntity> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public List<AccountEntity> getAccountsByUser(Long userId) {
        return accountRepository.findByUser_Id(userId);
    }

    @Override
    public void blockAccount(Long accountId) {
        AccountEntity account = getAccountById(accountId);
        account.setStatus(Status.INACTIVE);
        accountRepository.save(account);
    }

    @Override
    public void activateAccount(Long accountId) {
        AccountEntity account = getAccountById(accountId);
        account.setStatus(Status.ACTIVE);
        accountRepository.save(account);
    }

    @Override
    public void deleteAccount(Long accountId) {
        accountRepository.deleteById(accountId);
    }
}
