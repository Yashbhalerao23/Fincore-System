package com.example.FinCoreSystem.Dto.Request;

import lombok.Data;

@Data
public class KycSubmitRequestDto {
    private Long userId;
    private String aadharNumber; // Full 12 digits
    private String panNumber;    // 10 digits
    private String userPhoto;    // Base64 or URL
}
