package com.example.FinCoreSystem.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginResponseDto {

    private String accessToken;

    private String refreshToken;

    private String role;

    private String redirect;

    private boolean mfaRequired;
}