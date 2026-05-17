package com.example.FinCoreSystem.Entity;

import com.example.FinCoreSystem.Enum.BillCategory;
import com.example.FinCoreSystem.Enum.Status;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "billers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BillerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billerId;

    @Column(nullable = false, length = 100)
    private String billerName;           // e.g. "BESCOM", "Airtel", "Tata Sky"

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private BillCategory category;

    @Column(length = 50)
    private String providerBillerId;     // BBPS biller ID

    @Column(length = 200)
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status;

    private String inputFields;          // JSON: ["consumerNumber","mobileNumber"]
}
