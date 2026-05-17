package com.example.FinCoreSystem.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;

    // =====================================================
    // SECRET READ FROM application.properties (not hardcoded)
    // =====================================================
    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // ================= GENERATE TOKEN =================
    public String generateToken(String email, String role, String type, Long userId) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .claim("type", type)
                .claim("userId", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60)) // 1 hour
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ================= GENERATE TOKEN WITH ORG ID =================
    public String generateToken(String email, String role, String type, Long userId, Long orgId) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .claim("type", type)
                .claim("userId", userId)
                .claim("orgId", orgId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60)) // 1 hour
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ================= EXTRACT EMAIL =================
    public String extractEmail(String token) {
        return parse(token).getSubject();
    }

    // ================= EXTRACT ROLE =================
    public String extractRole(String token) {
        return parse(token).get("role", String.class);
    }

    // ================= EXTRACT USER ID =================
    public Long extractUserId(String token) {
        return parse(token).get("userId", Long.class);
    }

    // ================= VALIDATE =================
    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ================= PARSE =================
    private Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
