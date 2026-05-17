package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.LinkedBankAccountEntity;
import com.example.FinCoreSystem.Enum.KycStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LinkedBankAccountRepository extends JpaRepository<LinkedBankAccountEntity, Long> {
    List<LinkedBankAccountEntity> findByUser_Id(Long userId);
    
    Optional<LinkedBankAccountEntity> findByUser_IdAndIsPrimaryTrue(Long userId);
    
    List<LinkedBankAccountEntity> findByUser_IdAndVerificationStatus(Long userId, KycStatus status);
    
    // Fixed: Changed maskedAccountNumber to accountNumber
    boolean existsByUser_IdAndIfscCodeAndAccountNumber(Long userId, String ifscCode, String accountNumber);
}
