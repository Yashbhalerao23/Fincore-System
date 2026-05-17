package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.BeneficiaryStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BeneficiaryResponseDto {
    private Long id;
    private Long userId;
    private String accountHolderName;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String upiId;
    private String nickname;
    private BeneficiaryStatus status;
    private boolean isUpiTransfer;
    private LocalDateTime createdAt;
}
