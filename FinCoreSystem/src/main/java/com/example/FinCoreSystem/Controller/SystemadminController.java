package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Response.OrgUserResponseDto;
import com.example.FinCoreSystem.Dto.Response.OrganisationResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserRegisterResponseDto;
import com.example.FinCoreSystem.Services.SystemAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system-admin")
@RequiredArgsConstructor
public class SystemadminController {

    private final SystemAdminService systemAdminService;

    // ---------------- APPROVE ORG ----------------
    @PutMapping("/approve/org/{orgId}")
    public String approveOrg(@PathVariable Long orgId) {
        return systemAdminService.approveOrganisation(orgId);
    }

    // ---------------- REJECT ORG ----------------
    @PutMapping("/reject/org/{orgId}")
    public String rejectOrg(@PathVariable Long orgId) {
        return systemAdminService.rejectOrganisation(orgId);
    }

    // ---------------- APPROVE ORG USER ----------------
    @PutMapping("/approve/user/{userOrgId}")
    public String approveUser(@PathVariable Long userOrgId) {
        return systemAdminService.approveUser(userOrgId);
    }

    // ---------------- REJECT ORG USER ----------------
    @PutMapping("/reject/user/{userOrgId}")
    public String rejectUser(@PathVariable Long userOrgId) {
        return systemAdminService.rejectUser(userOrgId);
    }

    // ---------------- APPROVE CUSTOMER ----------------
    @PutMapping("/approve/customer/{userId}")
    public String approveCustomer(@PathVariable Long userId) {
        return systemAdminService.approveCustomer(userId);
    }

    // ---------------- REJECT CUSTOMER ----------------
    @PutMapping("/reject/customer/{userId}")
    public String rejectCustomer(@PathVariable Long userId) {
        return systemAdminService.rejectCustomer(userId);
    }

    // ---------------- PENDING ORGANISATIONS ----------------
    @GetMapping("/pending/organisations")
    public List<OrganisationResponseDto> getPendingOrganisations() {
        return systemAdminService.getPendingOrganisations();
    }

    // ---------------- PENDING ORG USERS ----------------
    @GetMapping("/pending/users")
    public List<OrgUserResponseDto> getPendingOrgUsers() {
        return systemAdminService.getPendingOrgUsers();
    }

    // ---------------- PENDING CUSTOMERS ----------------
    @GetMapping("/pending/customers")
    public List<UserRegisterResponseDto> getPendingCustomers() {
        return systemAdminService.getPendingCustomers();
    }
}
