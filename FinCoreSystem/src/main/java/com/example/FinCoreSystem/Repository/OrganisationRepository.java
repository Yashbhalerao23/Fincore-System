package com.example.FinCoreSystem.Repository;

import com.example.FinCoreSystem.Entity.OrganisationEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganisationRepository extends JpaRepository<OrganisationEntity,Long> {
    List<OrganisationEntity> findByStatus(Status status);
    List<OrganisationEntity> findByApprovalStatus(ApproveStatus approvalStatus);
    List<OrganisationEntity> findByStatusAndApprovalStatus(Status status, ApproveStatus approvalStatus);
}
