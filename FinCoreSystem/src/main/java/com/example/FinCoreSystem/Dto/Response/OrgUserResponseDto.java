package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.OrganisationRole;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Enum.UserType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrgUserResponseDto {
    private Long id;
    private Long userId;
    private String firstname;
    private String lastname;
    private String email;
    private String phoneNo;
    private UserType userType;
    private Status userStatus;
    private Long orgId;
    private String orgName;
    private OrganisationRole orgRole;
    private ApproveStatus approvalStatus;
}
