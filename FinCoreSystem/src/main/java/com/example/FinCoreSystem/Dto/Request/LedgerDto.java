package com.example.FinCoreSystem.Dto.Request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LedgerDto {

        private Long transactionId;
        private Long fromAccountId;
        private Long toAccountId;
    }

