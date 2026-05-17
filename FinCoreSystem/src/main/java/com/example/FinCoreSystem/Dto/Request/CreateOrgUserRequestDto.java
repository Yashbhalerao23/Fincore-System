package com.example.FinCoreSystem.Dto.Request;

import lombok.Data;

@Data
public class CreateOrgUserRequestDto {

    private Long orgId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String password;
    private String orgRole; // FINANCE / CHECKER
}
