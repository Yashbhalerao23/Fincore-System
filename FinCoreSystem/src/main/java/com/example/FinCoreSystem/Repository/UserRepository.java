package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Enum.UserType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface UserRepository extends JpaRepository<UserEntity,Long> {

    boolean existsByEmail(String email);
    Optional<UserEntity> findByEmail(String email);
    List<UserEntity> findByUserTypeAndStatus(UserType userType, Status status);
    List<UserEntity> findByUserType(UserType userType);
}
