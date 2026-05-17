package com.example.FinCoreSystem.Entity;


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
    @Table(name = "auth_session")
    public class AuthSession {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long sessionId;

        @ManyToOne
        private UserEntity user;

        private String jwtToken;
        private String refreshToken;

        private String ipAddress;
        private String deviceInfo;

        private LocalDateTime expiryTime;
    }

