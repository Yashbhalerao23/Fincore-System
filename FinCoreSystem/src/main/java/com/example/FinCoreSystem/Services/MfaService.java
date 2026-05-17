package com.example.FinCoreSystem.Services;

public interface MfaService {


        // GENERATE SECRET KEY
        String generateSecret();

        // VERIFY OTP
        boolean verifyOtp(String secret, int code);

        // GENERATE QR URL
        String getQrUrl(String secret, String email, String issuer);
    }

