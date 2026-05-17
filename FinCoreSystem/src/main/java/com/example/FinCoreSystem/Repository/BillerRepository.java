package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.BillerEntity;
import com.example.FinCoreSystem.Enum.BillCategory;
import com.example.FinCoreSystem.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillerRepository extends JpaRepository<BillerEntity, Long> {
    List<BillerEntity> findByCategory(BillCategory category);
    List<BillerEntity> findByCategoryAndStatus(BillCategory category, Status status);
}
