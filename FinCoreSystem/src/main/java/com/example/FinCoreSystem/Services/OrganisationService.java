package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.OrganisationRequestDto;
import com.example.FinCoreSystem.Entity.OrganisationEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;

import java.util.List;

public interface OrganisationService {
    OrganisationEntity createOrganisation(OrganisationRequestDto dto);
    OrganisationEntity getOrganisation(Long orgId);
    List<OrganisationEntity> getAllOrganisations();
    List<OrganisationEntity> getOrganisations(Status status, ApproveStatus approvalStatus);
    OrganisationEntity updateOrganisation(Long orgId, OrganisationRequestDto dto);
    void activateOrganisation(Long orgId);
    void blockOrganisation(Long orgId);
    void deleteOrganisation(Long orgId);
}
