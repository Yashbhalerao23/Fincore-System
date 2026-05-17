package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Entity.UserOrgEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserOrgRepository  extends JpaRepository<UserOrgEntity,Long> {

    Optional<UserOrgEntity> findByUser(UserEntity user);
    List<UserOrgEntity> findByOrganization_Id(Long orgId);
    List<UserOrgEntity> findByUser_Status(Status status);
    List<UserOrgEntity> findByApprovalStatus(ApproveStatus approvalStatus);
    List<UserOrgEntity> findByUser_StatusAndApprovalStatus(Status status, ApproveStatus approvalStatus);
}
