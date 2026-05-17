package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.ExternalTransactionEntity;
import com.example.FinCoreSystem.Enum.ExternalProvider;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExternalTransactionRepository extends JpaRepository<ExternalTransactionEntity, Long> {
    Optional<ExternalTransactionEntity> findByExternalTxnId(String externalTxnId);
    Optional<ExternalTransactionEntity> findByProviderReferenceId(String providerReferenceId);
    List<ExternalTransactionEntity> findByTransaction_TxnId(Long txnId);
    List<ExternalTransactionEntity> findByProviderAndStatus(ExternalProvider provider, TransactionStatus status);
}
