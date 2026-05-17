package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.AuditLogs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<AuditLogs,Long> {
    List<AuditLogs> findByUser_Id(Long userId);
}
