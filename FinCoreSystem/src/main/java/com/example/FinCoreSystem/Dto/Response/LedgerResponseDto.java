package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.LegerEntryType;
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
public class LedgerResponseDto {
    private Long ledgerId;
    private Long transactionId;
    private Long accountId;
    private LegerEntryType entryType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime timestamp;
}
