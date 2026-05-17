package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.AccountType;
import com.example.FinCoreSystem.Enum.Status;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountDto {

    @NotNull
    private Long userId; // Changed from user_id to userId

    private Long orgId;  // Changed from org_id to orgId

    @NotNull
    private AccountType accountType; 

    @NotNull
    private BigDecimal balance;

    @NotNull
    private Status status;
}
