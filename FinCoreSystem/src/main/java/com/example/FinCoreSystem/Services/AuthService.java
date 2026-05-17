package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.MfaVerifyRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserLoginRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserRegisterRequestDto;
import com.example.FinCoreSystem.Dto.Response.MfaQrResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserLoginResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserRegisterResponseDto;

public interface AuthService {
    MfaQrResponseDto registerUser(UserRegisterRequestDto dto);

    MfaQrResponseDto setupSystemAdminMfa(UserLoginRequestDto dto);

    // ---------------- LOGIN ----------------
    UserLoginResponseDto login(UserLoginRequestDto dto);

    // ---------------- REFRESH TOKEN ----------------
    UserLoginResponseDto refreshToken(String refreshToken);

    // ---------------- LOGOUT ----------------
    String logout(String email);

    // ---------------- MFA VERIFY ----------------
    UserLoginResponseDto verifyMfa(MfaVerifyRequestDto dto);
}
