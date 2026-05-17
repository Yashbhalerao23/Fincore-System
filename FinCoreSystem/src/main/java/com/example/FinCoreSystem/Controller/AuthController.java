package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.MfaVerifyRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserLoginRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserRegisterRequestDto;
import com.example.FinCoreSystem.Dto.Response.MfaQrResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserLoginResponseDto;
import com.example.FinCoreSystem.Services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // =====================================================
    // REGISTER
    // =====================================================

    @PostMapping("/register")
    public ResponseEntity<MfaQrResponseDto> register(
            @RequestBody UserRegisterRequestDto dto
    ) {

        MfaQrResponseDto response =
                authService.registerUser(dto);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // SYSTEM ADMIN MFA SETUP
    // Disable or protect this endpoint before production.
    // =====================================================

    @PostMapping("/system-admin/mfa/setup")
    public ResponseEntity<MfaQrResponseDto> setupSystemAdminMfa(
            @RequestBody UserLoginRequestDto dto
    ) {

        MfaQrResponseDto response =
                authService.setupSystemAdminMfa(dto);

        return ResponseEntity.ok(response);
    }
    // =====================================================
    // LOGIN
    // =====================================================

    @PostMapping("/login")
    public ResponseEntity<UserLoginResponseDto> login(
            @RequestBody UserLoginRequestDto dto
    ) {

        UserLoginResponseDto response =
                authService.login(dto);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // MFA VERIFY
    // =====================================================

    @PostMapping("/mfa/verify")
    public ResponseEntity<UserLoginResponseDto> verifyMfa(
            @RequestBody MfaVerifyRequestDto dto
    ) {

        UserLoginResponseDto response =
                authService.verifyMfa(dto);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // REFRESH TOKEN
    // =====================================================

    @PostMapping("/refresh-token")
    public ResponseEntity<UserLoginResponseDto> refreshToken(
            @RequestParam String refreshToken
    ) {

        UserLoginResponseDto response =
                authService.refreshToken(refreshToken);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // LOGOUT
    // =====================================================

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestParam String email
    ) {

        String response = authService.logout(email);

        return ResponseEntity.ok(response);
    }
}
