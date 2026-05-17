package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.TransactionStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentTransactionRequestDto {
    private Long transactionId;
    private String gateway;
    private String orderId;
    private TransactionStatus status;
    private String responseData;
}
