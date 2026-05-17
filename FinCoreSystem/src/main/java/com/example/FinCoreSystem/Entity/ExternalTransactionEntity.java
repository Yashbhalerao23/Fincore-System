package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.ExternalProvider;
import com.example.FinCoreSystem.Enum.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "external_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ExternalTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "txn_id")
    private TransactionEntity transaction;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private ExternalProvider provider;   // SETU / RAZORPAY / UPI / BBPS

    @Column(length = 100)
    private String externalTxnId;        // provider's transaction ID

    @Column(length = 100)
    private String providerReferenceId;  // provider's reference/order ID

    @Lob
    private String requestPayload;       // JSON sent to provider

    @Lob
    private String responsePayload;      // JSON received from provider

    @Lob
    private String webhookData;          // webhook payload from provider

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TransactionStatus status;

    private String failureReason;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
