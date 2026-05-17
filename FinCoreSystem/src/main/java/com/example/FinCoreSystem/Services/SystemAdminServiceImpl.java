package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Response.OrgUserResponseDto;
import com.example.FinCoreSystem.Dto.Response.OrganisationResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserRegisterResponseDto;
import com.example.FinCoreSystem.Entity.*;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Enum.UserType;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Mapper.UserMapper;
import com.example.FinCoreSystem.Repository.*;
import com.example.FinCoreSystem.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemAdminServiceImpl implements SystemAdminService {

    private final SystemAdminRepository systemAdminRepository;
    private final OrganisationRepository organisationRepository;
    private final UserOrgRepository userOrgRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    // ---------------- APPROVE ORG ----------------
    @Override
    public String approveOrganisation(Long orgId) {
        OrganisationEntity org = organisationRepository.findById(orgId)
                .orElseThrow(() -> new RuntimeException("Org not found"));
        org.setApprovalStatus(ApproveStatus.APPROVED);
        org.setStatus(Status.ACTIVE);
        organisationRepository.save(org);
        return "Organisation Approved";
    }

    // ---------------- REJECT ORG ----------------
    @Override
    public String rejectOrganisation(Long orgId) {
        OrganisationEntity org = organisationRepository.findById(orgId)
                .orElseThrow(() -> new RuntimeException("Org not found"));
        org.setApprovalStatus(ApproveStatus.REJECTED);
        org.setStatus(Status.INACTIVE);
        organisationRepository.save(org);
        return "Organisation Rejected";
    }

    // ---------------- APPROVE ORG USER ----------------
    @Override
    public String approveUser(Long userOrgId) {
        UserOrgEntity userOrg = userOrgRepository.findById(userOrgId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // auto approve the linked org as well
        OrganisationEntity org = userOrg.getOrganization();
        if (org.getApprovalStatus() != ApproveStatus.APPROVED) {
            org.setApprovalStatus(ApproveStatus.APPROVED);
            org.setStatus(Status.ACTIVE);
            organisationRepository.save(org);
        }

        userOrg.setApprovalStatus(ApproveStatus.APPROVED);
        UserEntity user = userOrg.getUser();
        user.setStatus(Status.ACTIVE);
        userRepository.save(user);
        userOrgRepository.save(userOrg);
        return "User Approved";
    }

    // ---------------- REJECT ORG USER ----------------
    @Override
    public String rejectUser(Long userOrgId) {
        UserOrgEntity userOrg = userOrgRepository.findById(userOrgId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userOrg.setApprovalStatus(ApproveStatus.REJECTED);
        UserEntity user = userOrg.getUser();
        user.setStatus(Status.INACTIVE);
        userRepository.save(user);
        userOrgRepository.save(userOrg);
        return "User Rejected";
    }

    // ---------------- APPROVE CUSTOMER ----------------
    @Override
    public String approveCustomer(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        user.setStatus(Status.ACTIVE);
        userRepository.save(user);
        return "Customer Approved";
    }

    // ---------------- REJECT CUSTOMER ----------------
    @Override
    public String rejectCustomer(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        user.setStatus(Status.INACTIVE);
        userRepository.save(user);
        return "Customer Rejected";
    }

    // ---------------- PENDING ORGANISATIONS ----------------
    @Override
    public List<OrganisationResponseDto> getPendingOrganisations() {
        return organisationRepository.findByApprovalStatus(ApproveStatus.PENDING)
                .stream()
                .map(ResponseMapper::toOrganisationResponse)
                .toList();
    }

    // ---------------- PENDING ORG USERS ----------------
    @Override
    public List<OrgUserResponseDto> getPendingOrgUsers() {
        return userOrgRepository.findByApprovalStatus(ApproveStatus.PENDING)
                .stream()
                .map(ResponseMapper::toOrgUserResponse)
                .toList();
    }

    // ---------------- PENDING CUSTOMERS ----------------
    @Override
    public List<UserRegisterResponseDto> getPendingCustomers() {
        // returns ALL inactive users (CUSTOMER type only)
        // ORGANISATION type users appear in pending/users via UserOrgEntity
        return userRepository.findByUserTypeAndStatus(UserType.CUSTOMER, Status.INACTIVE)
                .stream()
                .map(UserMapper::toDto)
                .toList();
    }
}
