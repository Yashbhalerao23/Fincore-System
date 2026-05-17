package com.example.FinCoreSystem.Entity;


import com.example.FinCoreSystem.Converter.StatusConverter;
import com.example.FinCoreSystem.Enum.UserType;
import jakarta.persistence.*;
import com.example.FinCoreSystem.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
public class UserEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstname;

    @Column(nullable = false)
    private String lastname;

    @Column(nullable = false,length=255)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 15)
    private String phoneNo;

    private boolean mfaEnabled;

    @Column(length = 100)
    private String mfaSecret;

    private String lastLoginIp;

    private String lastDeviceId;

    @Enumerated(EnumType.STRING)
    private UserType userType;

    @Convert(converter = StatusConverter.class)
    @Column(length = 20)
    private Status status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
