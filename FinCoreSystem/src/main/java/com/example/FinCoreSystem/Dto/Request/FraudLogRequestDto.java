package com.example.FinCoreSystem.Dto.Request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FraudLogRequestDto {
    private Long transactionId;
    private String riskLevel;
    private String reason;
    private String status;
}
