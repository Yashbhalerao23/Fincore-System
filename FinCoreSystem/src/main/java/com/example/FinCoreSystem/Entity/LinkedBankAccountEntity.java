package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.ExternalProvider;
import com.example.FinCoreSystem.Enum.KycStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "linked_bank_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LinkedBankAccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false, length = 100)
    private String bankName; // e.g. State Bank of India

    @Column(nullable = false, length = 10)
    private String bankCode; // e.g. SBIN, HDFC

    @Column(nullable = false, length = 100)
    private String accountHolderName;

    @Column(nullable = false, length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 11)
    private String ifscCode;

    @Column(length = 50)
    private String upiId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private KycStatus verificationStatus; 

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ExternalProvider provider;   

    @Column(length = 100)
    private String providerReferenceId;  

    private boolean isPrimary;

    @CreationTimestamp
    private LocalDateTime linkedAt;
}
