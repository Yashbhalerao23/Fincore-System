package com.example.FinCoreSystem.Entity;
import com.example.FinCoreSystem.Converter.StatusConverter;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "organisation")
public class OrganisationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String orgName;

    private String industry;

    @Convert(converter = StatusConverter.class)
    @Column(length = 20)
    private Status status;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private ApproveStatus approvalStatus;


}
