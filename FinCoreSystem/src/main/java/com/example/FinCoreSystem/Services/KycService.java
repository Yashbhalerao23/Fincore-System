package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.KycSubmitRequestDto;
import com.example.FinCoreSystem.Dto.Response.KycResponseDto;
import com.example.FinCoreSystem.Entity.KycEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.KycStatus;
import com.example.FinCoreSystem.Repository.KycRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KycService {

    private final KycRepository kycRepository;
    private final UserRepository userRepository;

    public KycResponseDto submitKyc(KycSubmitRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        KycEntity kyc = kycRepository.findByUser(user).orElse(new KycEntity());

        if (kyc.getStatus() == KycStatus.APPROVED) {
            throw new RuntimeException("KYC already approved for this user");
        }

        // Simple PAN format validation
        if (dto.getPanNumber() != null && !isValidPan(dto.getPanNumber())) {
            throw new RuntimeException("Invalid PAN format. Expected format: ABCDE1234F");
        }

        kyc.setUser(user);
        kyc.setAadharNumber(dto.getAadharNumber());
        kyc.setPanNumber(dto.getPanNumber() != null ? dto.getPanNumber().toUpperCase() : null);
        kyc.setUserPhoto(dto.getUserPhoto()); // Single photo field
        kyc.setStatus(KycStatus.PENDING);
        kyc.setRejectionReason(null);

        return toDto(kycRepository.save(kyc));
    }

    public KycResponseDto approveKyc(Long kycId) {
        KycEntity kyc = kycRepository.findById(kycId)
                .orElseThrow(() -> new RuntimeException("KYC record not found"));
        kyc.setStatus(KycStatus.APPROVED);
        kyc.setVerifiedAt(LocalDateTime.now());
        return toDto(kycRepository.save(kyc));
    }

    public KycResponseDto rejectKyc(Long kycId, String reason) {
        KycEntity kyc = kycRepository.findById(kycId)
                .orElseThrow(() -> new RuntimeException("KYC record not found"));
        kyc.setStatus(KycStatus.REJECTED);
        kyc.setRejectionReason(reason);
        kyc.setVerifiedAt(LocalDateTime.now());
        return toDto(kycRepository.save(kyc));
    }

    public KycResponseDto getKycByUserId(Long userId) {
        KycEntity kyc = kycRepository.findByUser_Id(userId)
                .orElseThrow(() -> new RuntimeException("KYC not found for user"));
        return toDto(kyc);
    }

    public List<KycResponseDto> getKycByStatus(KycStatus status) {
        return kycRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    private boolean isValidPan(String pan) {
        return pan != null && pan.matches("[A-Z]{5}[0-9]{4}[A-Z]{1}");
    }

    private KycResponseDto toDto(KycEntity k) {
        KycResponseDto dto = new KycResponseDto();
        dto.setKycId(k.getId()); // Using getId() from updated KycEntity
        dto.setUserId(k.getUser().getId());
        dto.setUserEmail(k.getUser().getEmail());
        dto.setAadharNumber(k.getAadharNumber());
        dto.setPanNumber(k.getPanNumber());
        dto.setUserPhoto(k.getUserPhoto());
        dto.setStatus(k.getStatus());
        dto.setRejectionReason(k.getRejectionReason());
        dto.setVerifiedAt(k.getVerifiedAt());
        dto.setSubmittedAt(k.getSubmittedAt());
        return dto;
    }
}
