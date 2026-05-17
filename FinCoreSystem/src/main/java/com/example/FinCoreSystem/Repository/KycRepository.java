package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.KycEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.KycStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KycRepository extends JpaRepository<KycEntity, Long> {
    Optional<KycEntity> findByUser(UserEntity user);
    Optional<KycEntity> findByUser_Id(Long userId);
    List<KycEntity> findByStatus(KycStatus status);
    boolean existsByUser_Id(Long userId);
}
