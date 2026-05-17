package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.TransactionCategory;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequestDto {
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String narration;
    private String idempotencyKey;
    private TransactionCategory category;
    private Long initiatedByUserId;      // for org maker-checker flow
}
