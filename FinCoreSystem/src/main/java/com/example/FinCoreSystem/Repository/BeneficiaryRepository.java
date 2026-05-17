package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.BeneficiaryEntity;
import com.example.FinCoreSystem.Enum.BeneficiaryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, Long> {
    List<BeneficiaryEntity> findByUser_Id(Long userId);
    List<BeneficiaryEntity> findByUser_IdAndStatus(Long userId, BeneficiaryStatus status);
    Optional<BeneficiaryEntity> findByUser_IdAndAccountNumberAndIfscCode(Long userId, String accountNumber, String ifscCode);
    boolean existsByUser_IdAndUpiId(Long userId, String upiId);
}
