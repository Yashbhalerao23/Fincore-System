package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Converter.StatusConverter;
import com.example.FinCoreSystem.Enum.AccountType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.example.FinCoreSystem.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountId;

    @Column(unique = true, nullable = false, length = 20)
    private String accountNumber; // Format: 1000 + ID or random 12 digits

    @Column(unique = true, length = 50)
    private String upiId; // Format: firstname@fincore or custom

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id" , nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id")
    private OrganisationEntity organization; // nullable

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType; // SAVINGS, CURRENT, CORPORATE

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Convert(converter = StatusConverter.class)
    @Column(nullable = false, length = 20)
    private Status status;

    private LocalDateTime createdAt;
}
