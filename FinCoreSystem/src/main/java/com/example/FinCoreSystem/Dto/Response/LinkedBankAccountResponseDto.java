package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.ExternalProvider;
import com.example.FinCoreSystem.Enum.KycStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LinkedBankAccountResponseDto {
    private Long id;
    private Long userId;
    private String bankName;
    private String accountHolderName;
    private String maskedAccountNumber;
    private String ifscCode;
    private String upiId;
    private KycStatus verificationStatus;
    private ExternalProvider provider;
    private boolean isPrimary;
    private LocalDateTime linkedAt;
}
