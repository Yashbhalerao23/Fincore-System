package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.BeneficiaryStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "beneficiaries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BeneficiaryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;             // who saved this beneficiary

    @Column(nullable = false, length = 100)
    private String accountHolderName;

    @Column(nullable = false, length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 11)
    private String ifscCode;

    @Column(length = 100)
    private String bankName;

    @Column(length = 50)
    private String upiId;               // optional UPI ID

    @Column(length = 50)
    private String nickname;            // e.g. "Mom", "Office Vendor"

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private BeneficiaryStatus status;

    private boolean isUpiTransfer;      // true = use UPI, false = use IFSC

    @CreationTimestamp
    private LocalDateTime createdAt;
}
