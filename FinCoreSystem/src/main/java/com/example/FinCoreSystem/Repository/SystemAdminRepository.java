package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.SystemAdmin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemAdminRepository extends JpaRepository<SystemAdmin, Long> {

    Optional<SystemAdmin> findByEmail(String email);

    boolean existsByEmail(String email);
}
