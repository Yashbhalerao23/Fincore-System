package com.example.FinCoreSystem.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FraudLogResponseDto {
    private Long alertId;
    private Long transactionId;
    private String riskLevel;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
}
