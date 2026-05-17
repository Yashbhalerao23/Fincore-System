package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.AccountType;
import com.example.FinCoreSystem.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponseDto {
    private Long accountId;
    private Long userId;
    private String userEmail;
    private Long orgId;
    private String orgName;
    private AccountType accountType;
    private BigDecimal balance;
    private Status status;
    private LocalDateTime createdAt;
}
