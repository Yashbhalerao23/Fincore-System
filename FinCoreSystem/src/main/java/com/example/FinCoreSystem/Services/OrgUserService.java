package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.CreateOrgUserRequestDto;
import com.example.FinCoreSystem.Dto.Response.CreateOrgUserResponseDto;
import com.example.FinCoreSystem.Entity.UserOrgEntity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;

import java.util.List;

public interface OrgUserService {
    CreateOrgUserResponseDto createOrgUser(CreateOrgUserRequestDto dto);
    UserOrgEntity getOrgUser(Long userOrgId);
    List<UserOrgEntity> getAllOrgUsers();
    List<UserOrgEntity> getOrgUsers(Status userStatus, ApproveStatus approvalStatus);
    List<UserOrgEntity> getOrgUsersByOrganisation(Long orgId);
    void rejectOrgUser(Long userOrgId);
    void deleteOrgUser(Long userOrgId);
}
