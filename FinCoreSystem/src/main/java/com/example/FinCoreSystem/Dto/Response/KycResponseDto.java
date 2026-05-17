package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.KycStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KycResponseDto {
    private Long kycId;
    private Long userId;
    private String userEmail;
    private String aadharNumber;
    private String panNumber;
    private String userPhoto;
    private KycStatus status;
    private String rejectionReason;
    private LocalDateTime verifiedAt;
    private LocalDateTime submittedAt;
}
