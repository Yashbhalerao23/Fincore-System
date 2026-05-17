package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.TransactionEntity;
import com.example.FinCoreSystem.Enum.MakerCheckerStatus;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    List<TransactionEntity> findByFromAccount_AccountIdOrToAccount_AccountId(Long fromId, Long toId);

    List<TransactionEntity> findByStatus(TransactionStatus status);

    List<TransactionEntity> findByMakerCheckerStatus(MakerCheckerStatus status);

    List<TransactionEntity> findByIsFlaggedTrue();

    long countByFromAccountAndCreatedAtAfter(AccountEntity fromAccount, LocalDateTime after);

    @Query("SELECT t FROM TransactionEntity t WHERE t.fromAccount.accountId = :accountId OR t.toAccount.accountId = :accountId ORDER BY t.createdAt DESC")
    List<TransactionEntity> findHistoryByAccountId(@Param("accountId") Long accountId);
}
