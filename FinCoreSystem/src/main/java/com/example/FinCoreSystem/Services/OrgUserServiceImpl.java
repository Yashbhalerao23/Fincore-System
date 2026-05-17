package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.CreateOrgUserRequestDto;
import com.example.FinCoreSystem.Dto.Response.CreateOrgUserResponseDto;
import com.example.FinCoreSystem.Entity.OrganisationEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Entity.UserOrgEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.OrganisationRole;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Enum.UserType;
import com.example.FinCoreSystem.Repository.OrganisationRepository;
import com.example.FinCoreSystem.Repository.SystemAdminRepository;
import com.example.FinCoreSystem.Repository.UserOrgRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class OrgUserServiceImpl implements OrgUserService {

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final UserOrgRepository userOrgRepository;
    private final SystemAdminRepository systemAdminRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public CreateOrgUserResponseDto createOrgUser(CreateOrgUserRequestDto dto) {
        if (userRepository.existsByEmail(dto.getEmail()) || systemAdminRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        OrganisationEntity org = organisationRepository.findById(dto.getOrgId())
                .orElseThrow(() -> new RuntimeException("Organisation not found"));

        OrganisationRole role = OrganisationRole.valueOf(dto.getOrgRole().trim().toUpperCase(Locale.ROOT));

        UserEntity user = new UserEntity();
        user.setFirstname(dto.getFirstName());
        user.setLastname(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNo(dto.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setUserType(UserType.ORGANISATION);
        user.setStatus(Status.INACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        UserEntity savedUser = userRepository.save(user);

        UserOrgEntity userOrg = new UserOrgEntity();
        userOrg.setUser(savedUser);
        userOrg.setOrganization(org);
        userOrg.setOrgRole(role);
        userOrg.setApprovalStatus(ApproveStatus.PENDING);
        userOrgRepository.save(userOrg);

        return new CreateOrgUserResponseDto("Org user created and pending approval", savedUser.getEmail(), role.name());
    }

    @Override
    public UserOrgEntity getOrgUser(Long userOrgId) {
        return userOrgRepository.findById(userOrgId)
                .orElseThrow(() -> new RuntimeException("Organisation user not found"));
    }

    @Override
    public List<UserOrgEntity> getAllOrgUsers() {
        return userOrgRepository.findAll();
    }

    @Override
    public List<UserOrgEntity> getOrgUsers(Status userStatus, ApproveStatus approvalStatus) {
        if (userStatus != null && approvalStatus != null) {
            return userOrgRepository.findByUser_StatusAndApprovalStatus(userStatus, approvalStatus);
        }

        if (userStatus != null) {
            return userOrgRepository.findByUser_Status(userStatus);
        }

        if (approvalStatus != null) {
            return userOrgRepository.findByApprovalStatus(approvalStatus);
        }

        return userOrgRepository.findAll();
    }

    @Override
    public List<UserOrgEntity> getOrgUsersByOrganisation(Long orgId) {
        return userOrgRepository.findByOrganization_Id(orgId);
    }

    @Override
    public void rejectOrgUser(Long userOrgId) {
        UserOrgEntity userOrg = getOrgUser(userOrgId);
        userOrg.setApprovalStatus(ApproveStatus.REJECTED);
        userOrg.getUser().setStatus(Status.INACTIVE);
        userOrgRepository.save(userOrg);
    }

    @Override
    public void deleteOrgUser(Long userOrgId) {
        userOrgRepository.delete(getOrgUser(userOrgId));
    }
}
