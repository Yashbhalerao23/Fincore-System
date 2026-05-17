package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bill_payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BillPaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity debitAccount;  // internal account debited

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biller_id", nullable = false)
    private BillerEntity biller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "txn_id")
    private TransactionEntity transaction;

    @Column(nullable = false, length = 50)
    private String consumerNumber;       // electricity/mobile/DTH number

    @Column(precision = 19, scale = 2)
    private BigDecimal billAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal convenienceFee;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(length = 100)
    private String providerReceiptId;    // BBPS receipt number

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TransactionStatus status;

    private String failureReason;

    @Lob
    private String billFetchResponse;    // raw JSON from provider

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;
}
