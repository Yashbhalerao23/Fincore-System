package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.BillPaymentEntity;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillPaymentRepository extends JpaRepository<BillPaymentEntity, Long> {
    List<BillPaymentEntity> findByUser_Id(Long userId);
    List<BillPaymentEntity> findByUser_IdAndStatus(Long userId, TransactionStatus status);
    List<BillPaymentEntity> findByDebitAccount_AccountId(Long accountId);
}
