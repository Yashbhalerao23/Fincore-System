package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.LegerEntryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
    @Table(name = "ledger")
    public class LedgerEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long ledgerId;

        @ManyToOne
        @JoinColumn(name = "txn_id")
        private TransactionEntity transaction;

        @ManyToOne
        @JoinColumn(name = "account_id")
        private AccountEntity account;

        @Enumerated(EnumType.STRING)
        private LegerEntryType entryType; // DEBIT, CREDIT

        private BigDecimal amount;

        private BigDecimal balanceAfter;

        private LocalDateTime timestamp;
    }
