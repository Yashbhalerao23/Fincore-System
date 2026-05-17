package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Response.OrgUserResponseDto;
import com.example.FinCoreSystem.Dto.Response.OrganisationResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserRegisterResponseDto;

import java.util.List;

public interface SystemAdminService {

    // ---- ORG USER ----
    String approveOrganisation(Long orgId);
    String rejectOrganisation(Long orgId);

    // ---- USER ----
    String approveUser(Long userOrgId);
    String rejectUser(Long userOrgId);

    // ---- CUSTOMER ----
    String approveCustomer(Long userId);
    String rejectCustomer(Long userId);

    // ---- PENDING LISTS ----
    List<OrganisationResponseDto> getPendingOrganisations();
    List<OrgUserResponseDto> getPendingOrgUsers();
    List<UserRegisterResponseDto> getPendingCustomers();
}
