package com.example.FinCoreSystem.Dto.Request;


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
    public class TransactionRequestDto {


        @NotNull
        private Long fromAccountId;
        @NotNull
        private Long toAccountId;
        @NotNull
        private BigDecimal amount;


    }


