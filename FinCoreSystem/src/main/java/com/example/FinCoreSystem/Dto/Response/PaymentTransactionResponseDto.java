package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransactionResponseDto {
    private Long paymentId;
    private Long transactionId;
    private String gateway;
    private String orderId;
    private TransactionStatus status;
    private String responseData;
    private LocalDateTime createdAt;
}
