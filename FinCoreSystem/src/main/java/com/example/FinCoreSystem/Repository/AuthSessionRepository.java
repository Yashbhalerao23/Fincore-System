package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.AuthSession;
import com.example.FinCoreSystem.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthSessionRepository  extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByRefreshToken(String refreshToken);



    void deleteByUser(UserEntity user);
}
