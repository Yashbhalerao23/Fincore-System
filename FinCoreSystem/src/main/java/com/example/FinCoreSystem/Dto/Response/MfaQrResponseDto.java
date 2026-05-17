package com.example.FinCoreSystem.Dto.Response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MfaQrResponseDto {

    private String qrUrl;

    private String message;
}
