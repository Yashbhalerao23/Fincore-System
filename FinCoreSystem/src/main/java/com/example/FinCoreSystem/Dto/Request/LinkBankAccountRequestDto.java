package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.ExternalProvider;
import lombok.Data;

@Data
public class LinkBankAccountRequestDto {
    private Long userId;
    private String bankName;
    private String accountHolderName;
    private String accountNumber;       // full number — will be masked before save
    private String ifscCode;
    private String upiId;
    private ExternalProvider provider;
    private boolean isPrimary;
}
