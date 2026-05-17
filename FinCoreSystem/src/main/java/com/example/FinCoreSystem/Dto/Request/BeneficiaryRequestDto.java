package com.example.FinCoreSystem.Dto.Request;

import lombok.Data;

@Data
public class BeneficiaryRequestDto {
    private Long userId;
    private String accountHolderName;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String upiId;
    private String nickname;
    private boolean isUpiTransfer;
}
