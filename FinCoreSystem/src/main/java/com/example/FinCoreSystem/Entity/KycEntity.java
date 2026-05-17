package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.KycStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_details")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class KycEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false, length = 12, unique = true)
    private String aadharNumber;

    @Column(nullable = false, length = 10, unique = true)
    private String panNumber;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String userPhoto; // Single photo (selfie or document) as Base64 or URL

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private KycStatus status; // PENDING, APPROVED, REJECTED

    private String rejectionReason;

    @CreationTimestamp
    private LocalDateTime submittedAt;

    private LocalDateTime verifiedAt;
}
