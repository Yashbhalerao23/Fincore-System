package com.example.FinCoreSystem.Dto.Request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FlexTransferRequestDto {

    private Long fromAccountId;       // always required — sender's account

    // ONE of these three must be provided for the recipient
    private Long toAccountId;         // transfer by internal account ID
    private String toEmail;           // transfer by registered email
    private String toUpiId;           // transfer by UPI ID (email format)

    private BigDecimal amount;
    private String narration;
    private String idempotencyKey;
}
