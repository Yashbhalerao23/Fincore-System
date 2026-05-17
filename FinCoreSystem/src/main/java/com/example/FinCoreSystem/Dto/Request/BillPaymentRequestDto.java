package com.example.FinCoreSystem.Dto.Request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillPaymentRequestDto {
    private Long userId;
    private Long accountId;
    private Long billerId;
    private String consumerNumber;
    private BigDecimal billAmount;
    private BigDecimal convenienceFee;
}
