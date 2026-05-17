package  com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.AccountDto;
import com.example.FinCoreSystem.Entity.AccountEntity;

import java.util.List;

public interface AccountService {

    AccountEntity createAccount(AccountDto dto);

    AccountEntity getAccountById(Long accountId);

    List<AccountEntity> getAllAccounts();

    List<AccountEntity> getAccountsByUser(Long userId);

    void blockAccount(Long accountId);

    void activateAccount(Long accountId);

    void deleteAccount(Long accountId);
}