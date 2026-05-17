package com.example.FinCoreSystem.Mapper;


import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import com.example.FinCoreSystem.Entity.TransactionEntity;

    public class TransactionEventMapper {

        public static TransactionEventDto toDto(TransactionEntity txn) {

            TransactionEventDto dto = new TransactionEventDto();

            dto.setTransactionId(txn.getTxnId());

            dto.setFromAccountId(txn.getFromAccount().getAccountId());
            dto.setToAccountId(txn.getToAccount().getAccountId());

            dto.setAmount(txn.getAmount());

            dto.setStatus(txn.getStatus().name());

            dto.setTimestamp(txn.getCreatedAt());

            return dto;
        }
    }
