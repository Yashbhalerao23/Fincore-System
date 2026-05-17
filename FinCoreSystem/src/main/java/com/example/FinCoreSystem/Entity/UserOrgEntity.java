package com.example.FinCoreSystem.Entity;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.OrganisationRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "user_org")
public class UserOrgEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "user_id")
        private UserEntity user;

        @ManyToOne
        @JoinColumn(name = "org_id")
        private OrganisationEntity organization;

        @Enumerated(EnumType.STRING)
        @Column(length = 20)
        private OrganisationRole orgRole;

        @Enumerated(EnumType.STRING)
        @Column(length = 20)
        private ApproveStatus approvalStatus;
}
