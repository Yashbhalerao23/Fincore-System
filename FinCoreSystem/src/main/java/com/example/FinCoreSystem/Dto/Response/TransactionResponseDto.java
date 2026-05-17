package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.MakerCheckerStatus;
import com.example.FinCoreSystem.Enum.TransactionCategory;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import com.example.FinCoreSystem.Enum.TransactionType;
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
public class TransactionResponseDto {
    private Long txnId;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private TransactionType txnType;
    private TransactionStatus status;
    private String transactionReference;
    private String narration;
    private TransactionCategory category;
    private MakerCheckerStatus makerCheckerStatus;
    private boolean isFlagged;
    private String flagReason;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
