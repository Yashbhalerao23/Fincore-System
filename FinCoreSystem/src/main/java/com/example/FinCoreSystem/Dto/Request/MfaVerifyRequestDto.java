package com.example.FinCoreSystem.Dto.Request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MfaVerifyRequestDto {

    @NotBlank
    private String email;

    @NotBlank
    @JsonAlias("mfaCode") // This allows both "otp" and "mfaCode" from frontend
    private String otp;
}
