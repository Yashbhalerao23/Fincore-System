package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.TransactionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BillPaymentResponseDto {
    private Long id;
    private Long userId;
    private String userEmail;
    private Long accountId;
    private String billerName;
    private String billerCategory;
    private String consumerNumber;
    private BigDecimal billAmount;
    private BigDecimal convenienceFee;
    private BigDecimal totalAmount;
    private String providerReceiptId;
    private TransactionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
