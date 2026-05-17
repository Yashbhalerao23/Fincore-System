package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long txnId;

    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private AccountEntity fromAccount;

    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private AccountEntity toAccount;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TransactionType txnType;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TransactionStatus status;

    // ---- NEW FIELDS ----

    @Column(unique = true, length = 50)
    private String transactionReference;  // e.g. TXN20240115XXXXXX

    @Column(length = 255)
    private String narration;             // e.g. "Salary for January"

    @Column(unique = true, length = 100)
    private String idempotencyKey;        // prevent duplicate transactions

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TransactionCategory category; // NEFT / UPI / BILL_PAYMENT etc.

    // Maker-Checker fields for org transactions
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private MakerCheckerStatus makerCheckerStatus;

    @ManyToOne
    @JoinColumn(name = "initiated_by")
    private UserEntity initiatedBy;       // ORG_ADMIN who created

    @ManyToOne
    @JoinColumn(name = "checked_by")
    private UserEntity checkedBy;         // CHECKER who approved

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private UserEntity approvedBy;        // FINANCE who released

    private LocalDateTime checkedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime completedAt;

    // Fraud flags
    private boolean isFlagged;

    @Column(length = 255)
    private String flagReason;

    @Version
    private Long version;                 // optimistic locking

    @CreationTimestamp
    private LocalDateTime createdAt;
}
