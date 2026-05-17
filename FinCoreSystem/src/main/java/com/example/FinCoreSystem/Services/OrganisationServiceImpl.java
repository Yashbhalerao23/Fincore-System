package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.OrganisationRequestDto;
import com.example.FinCoreSystem.Entity.OrganisationEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisationServiceImpl implements OrganisationService {

    private final OrganisationRepository organisationRepository;

    @Override
    public OrganisationEntity createOrganisation(OrganisationRequestDto dto) {
        OrganisationEntity org = new OrganisationEntity();
        org.setOrgName(dto.getOrgName());
        org.setIndustry(dto.getIndustry());
        org.setStatus(Status.INACTIVE);
        org.setApprovalStatus(ApproveStatus.PENDING);
        org.setCreatedAt(LocalDateTime.now());
        return organisationRepository.save(org);
    }

    @Override
    public OrganisationEntity getOrganisation(Long orgId) {
        return organisationRepository.findById(orgId)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
    }

    @Override
    public List<OrganisationEntity> getAllOrganisations() {
        return organisationRepository.findAll();
    }

    @Override
    public List<OrganisationEntity> getOrganisations(Status status, ApproveStatus approvalStatus) {
        if (status != null && approvalStatus != null) {
            return organisationRepository.findByStatusAndApprovalStatus(status, approvalStatus);
        }

        if (status != null) {
            return organisationRepository.findByStatus(status);
        }

        if (approvalStatus != null) {
            return organisationRepository.findByApprovalStatus(approvalStatus);
        }

        return organisationRepository.findAll();
    }

    @Override
    public OrganisationEntity updateOrganisation(Long orgId, OrganisationRequestDto dto) {
        OrganisationEntity org = getOrganisation(orgId);
        org.setOrgName(dto.getOrgName());
        org.setIndustry(dto.getIndustry());
        return organisationRepository.save(org);
    }

    @Override
    public void activateOrganisation(Long orgId) {
        OrganisationEntity org = getOrganisation(orgId);
        org.setStatus(Status.ACTIVE);
        organisationRepository.save(org);
    }

    @Override
    public void blockOrganisation(Long orgId) {
        OrganisationEntity org = getOrganisation(orgId);
        org.setStatus(Status.INACTIVE);
        organisationRepository.save(org);
    }

    @Override
    public void deleteOrganisation(Long orgId) {
        organisationRepository.delete(getOrganisation(orgId));
    }
}
