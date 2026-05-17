package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.MfaVerifyRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserLoginRequestDto;
import com.example.FinCoreSystem.Dto.Request.UserRegisterRequestDto;
import com.example.FinCoreSystem.Dto.Response.MfaQrResponseDto;
import com.example.FinCoreSystem.Dto.Response.UserLoginResponseDto;
import com.example.FinCoreSystem.Entity.*;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.OrganisationRole;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Enum.UserType;
import com.example.FinCoreSystem.Mapper.UserMapper;
import com.example.FinCoreSystem.Repository.*;
import com.example.FinCoreSystem.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImp implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserOrgRepository userOrgRepository;
    private final OrganisationRepository organisationRepository;
    private final SystemAdminRepository systemAdminRepository;
    private final JwtService jwtService;
    private final AuthSessionRepository authSessionRepository;
    private final MfaService mfaService;

    // =====================================================
    // REGISTER
    // =====================================================
    @Override
    public MfaQrResponseDto registerUser(UserRegisterRequestDto dto) {

        if (userRepository.existsByEmail(dto.getEmail()) || systemAdminRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        UserEntity user = UserMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(Status.INACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        String secret = mfaService.generateSecret();
        user.setMfaSecret(secret);
        user.setMfaEnabled(true);

        UserEntity savedUser = userRepository.save(user);

        if (dto.getUserType() == UserType.ORGANISATION) {
            if (dto.getOrgName() == null || dto.getOrgName().isBlank()) {
                throw new RuntimeException("orgName is required for organisation registration");
            }
            OrganisationEntity org = new OrganisationEntity();
            org.setOrgName(dto.getOrgName());
            org.setIndustry(dto.getIndustry() != null ? dto.getIndustry() : "General");
            org.setStatus(Status.INACTIVE);
            org.setApprovalStatus(ApproveStatus.PENDING);
            org.setCreatedAt(LocalDateTime.now());
            OrganisationEntity savedOrg = organisationRepository.save(org);

            UserOrgEntity userOrg = new UserOrgEntity();
            userOrg.setUser(savedUser);
            userOrg.setOrganization(savedOrg);
            userOrg.setOrgRole(OrganisationRole.ORG_ADMIN);
            userOrg.setApprovalStatus(ApproveStatus.PENDING);
            userOrgRepository.save(userOrg);
        }

        String qrUrl = mfaService.getQrUrl(secret, savedUser.getEmail(), "FinCoreSystem");
        return new MfaQrResponseDto(qrUrl, "Registration successful. Scan QR in Google Authenticator.");
    }

    // =====================================================
    // SYSTEM ADMIN MFA SETUP
    // =====================================================
    @Override
    public MfaQrResponseDto setupSystemAdminMfa(UserLoginRequestDto dto) {

        SystemAdmin admin = systemAdminRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!admin.isActive()) throw new RuntimeException("Admin account is inactive");
        if (!passwordEncoder.matches(dto.getPassword(), admin.getPassword())) throw new RuntimeException("Invalid credentials");

        if (admin.getMfaSecret() == null || admin.getMfaSecret().isBlank()) {
            admin.setMfaSecret(mfaService.generateSecret());
            systemAdminRepository.save(admin);
        }

        String qrUrl = mfaService.getQrUrl(admin.getMfaSecret(), admin.getEmail(), "FinCoreSystem");
        return new MfaQrResponseDto(qrUrl, "System admin MFA setup QR. Scan it in Google Authenticator.");
    }

    // =====================================================
    // LOGIN
    // =====================================================
    @Override
    public UserLoginResponseDto login(UserLoginRequestDto dto) {

        // ---- SYSTEM ADMIN LOGIN ----
        Optional<SystemAdmin> optionalAdmin = systemAdminRepository.findByEmail(dto.getEmail());
        if (optionalAdmin.isPresent()) {
            SystemAdmin admin = optionalAdmin.get();
            if (!admin.isActive()) throw new RuntimeException("Admin account is inactive");
            if (!passwordEncoder.matches(dto.getPassword(), admin.getPassword())) throw new RuntimeException("Invalid credentials");
            if (admin.getMfaSecret() == null || admin.getMfaSecret().isBlank())
                throw new RuntimeException("System admin MFA is not setup. Use /auth/system-admin/mfa/setup first.");
            return new UserLoginResponseDto(null, null, "SYSTEM_ADMIN", "/mfa-verify", true);
        }

        // ---- NORMAL USER LOGIN ----
        UserEntity user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getStatus() != Status.ACTIVE)
            throw new RuntimeException("User account is inactive. Please wait for system admin approval.");
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        String role;
        if (user.getUserType() == UserType.CUSTOMER) {
            role = "CUSTOMER";
        } else {
            UserOrgEntity orgUser = userOrgRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Organisation role not found"));
            if (orgUser.getApprovalStatus() != ApproveStatus.APPROVED)
                throw new RuntimeException("User not approved by system admin");
            if (orgUser.getOrganization().getApprovalStatus() != ApproveStatus.APPROVED)
                throw new RuntimeException("Organisation not approved");
            role = orgUser.getOrgRole().name();
        }

        // FINANCE and CHECKER — skip MFA, return token directly
        if (role.equals("FINANCE") || role.equals("CHECKER") || !user.isMfaEnabled()) {
            return buildSessionAndReturn(user, role);
        }

        // Self-registered users — MFA required
        return new UserLoginResponseDto(null, null, role, "/mfa-verify", true);
    }

    // =====================================================
    // MFA VERIFY
    // =====================================================
    @Override
    public UserLoginResponseDto verifyMfa(MfaVerifyRequestDto dto) {

        // ---- SYSTEM ADMIN MFA ----
        Optional<SystemAdmin> optionalAdmin = systemAdminRepository.findByEmail(dto.getEmail());
        if (optionalAdmin.isPresent()) {
            SystemAdmin admin = optionalAdmin.get();
            if (!admin.isActive()) throw new RuntimeException("Admin account is inactive");
            if (admin.getMfaSecret() == null || admin.getMfaSecret().isBlank())
                throw new RuntimeException("System admin MFA is not setup.");
            if (!mfaService.verifyOtp(admin.getMfaSecret(), Integer.parseInt(dto.getOtp())))
                throw new RuntimeException("Invalid OTP");

            String token = jwtService.generateToken(admin.getEmail(), "SYSTEM_ADMIN", "SYSTEM_ADMIN", null);
            String refreshToken = UUID.randomUUID().toString();
            return new UserLoginResponseDto(token, refreshToken, "SYSTEM_ADMIN", "/system-admin/dashboard", false);
        }

        // ---- NORMAL USER MFA ----
        UserEntity user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isMfaEnabled() || user.getMfaSecret() == null || user.getMfaSecret().isBlank())
            throw new RuntimeException("MFA not set up for this user.");
        if (!mfaService.verifyOtp(user.getMfaSecret(), Integer.parseInt(dto.getOtp())))
            throw new RuntimeException("Invalid OTP");

        String role;
        if (user.getUserType() == UserType.CUSTOMER) {
            role = "CUSTOMER";
        } else {
            UserOrgEntity orgUser = userOrgRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Org role not found"));
            role = orgUser.getOrgRole().name();
        }

        return buildSessionAndReturn(user, role);
    }

    // =====================================================
    // REFRESH TOKEN
    // =====================================================
    @Override
    public UserLoginResponseDto refreshToken(String refreshToken) {

        AuthSession session = authSessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (session.getExpiryTime().isBefore(LocalDateTime.now())) {
            authSessionRepository.delete(session);
            throw new RuntimeException("Refresh token expired. Please login again.");
        }

        UserEntity user = session.getUser();
        String role;
        if (user.getUserType() == UserType.CUSTOMER) {
            role = "CUSTOMER";
        } else {
            UserOrgEntity orgUser = userOrgRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Org role not found"));
            role = orgUser.getOrgRole().name();
        }

        String newToken = jwtService.generateToken(user.getEmail(), role, user.getUserType().name(), user.getId());
        String newRefreshToken = UUID.randomUUID().toString();
        session.setJwtToken(newToken);
        session.setRefreshToken(newRefreshToken);
        session.setExpiryTime(LocalDateTime.now().plusDays(7));
        authSessionRepository.save(session);

        return new UserLoginResponseDto(newToken, newRefreshToken, role, redirectFor(role), false);
    }

    // =====================================================
    // LOGOUT
    // =====================================================
    @Override
    public String logout(String email) {
        Optional<UserEntity> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) return "Logout successful";
        authSessionRepository.deleteByUser(optionalUser.get());
        return "Logout successful";
    }

    // =====================================================
    // HELPER — build session + return response with userId in token
    // =====================================================
    private UserLoginResponseDto buildSessionAndReturn(UserEntity user, String role) {
        // For org users — include orgId in JWT so frontend can use it directly
        Long orgId = null;
        if (user.getUserType() == UserType.ORGANISATION) {
            orgId = userOrgRepository.findByUser(user)
                    .map(uo -> uo.getOrganization().getId())
                    .orElse(null);
        }

        String token = orgId != null
                ? jwtService.generateToken(user.getEmail(), role, user.getUserType().name(), user.getId(), orgId)
                : jwtService.generateToken(user.getEmail(), role, user.getUserType().name(), user.getId());

        String refreshToken = UUID.randomUUID().toString();

        AuthSession session = new AuthSession();
        session.setUser(user);
        session.setJwtToken(token);
        session.setRefreshToken(refreshToken);
        session.setExpiryTime(LocalDateTime.now().plusDays(7));
        authSessionRepository.save(session);

        return new UserLoginResponseDto(token, refreshToken, role, redirectFor(role), false);
    }

    private String redirectFor(String role) {
        return switch (role) {
            case "CUSTOMER"  -> "/customer/dashboard";
            case "ORG_ADMIN" -> "/org-admin/dashboard";
            case "FINANCE"   -> "/finance/dashboard";
            case "CHECKER"   -> "/checker/dashboard";
            default          -> "/unauthorized";
        };
    }
}
