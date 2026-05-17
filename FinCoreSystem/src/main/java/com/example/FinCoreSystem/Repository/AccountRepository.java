package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    List<AccountEntity> findByUser_Id(Long userId);
    
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
    
    Optional<AccountEntity> findByUpiId(String upiId);

    @Query("SELECT a FROM AccountEntity a WHERE a.user.email = :email AND a.status = 'ACTIVE'")
    List<AccountEntity> findActiveByUserEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.accountId = :id")
    Optional<AccountEntity> findByIdWithLock(Long id);
}
