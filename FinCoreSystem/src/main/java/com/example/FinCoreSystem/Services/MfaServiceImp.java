package com.example.FinCoreSystem.Services;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.stereotype.Service;


    @Service
    public class MfaServiceImp implements MfaService {

        private final GoogleAuthenticator gAuth =
                new GoogleAuthenticator();

        // ---------------- GENERATE SECRET ----------------
        @Override
        public String generateSecret() {

            GoogleAuthenticatorKey key =
                    gAuth.createCredentials();

            return key.getKey();
        }

        // ---------------- VERIFY OTP ----------------
        @Override
        public boolean verifyOtp(String secret, int code) {

            return gAuth.authorize(secret, code);
        }

        // ---------------- GENERATE QR URL ----------------
        @Override
        public String getQrUrl(
                String secret,
                String email,
                String issuer
        ) {

            return "otpauth://totp/"
                    + issuer + ":" + email
                    + "?secret=" + secret
                    + "&issuer=" + issuer;
        }
    }
