package com.example.FinCoreSystem.Dto.Response;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
    public class UserRegisterResponseDto {

        private Long id;

        private String firstname;

        private String lastname;

        private String email;

        private String phoneNo;

        private String userType;

        private String message;
    }
