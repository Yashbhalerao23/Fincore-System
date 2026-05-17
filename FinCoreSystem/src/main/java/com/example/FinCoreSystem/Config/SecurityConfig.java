package com.example.FinCoreSystem.Config;

import com.example.FinCoreSystem.Security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers("/auth/**").permitAll()

                        // SYSTEM_ADMIN only
                        .requestMatchers(
                                "/system-admin/**",
                                "/audit-logs/**",
                                "/fraud-alerts/**",
                                "/payment-transactions/**",
                                "/kyc/*/approve",
                                "/kyc/*/reject",
                                "/kyc/status/**"
                        ).hasRole("SYSTEM_ADMIN")

                        // CHECKER role
                        .requestMatchers(
                                "/transfers/pending/checker",
                                "/transfers/*/checker/**"
                        ).hasAnyRole("CHECKER", "SYSTEM_ADMIN")

                        // FINANCE role
                        .requestMatchers(
                                "/transfers/pending/finance",
                                "/transfers/*/finance/**"
                        ).hasAnyRole("FINANCE", "SYSTEM_ADMIN")

                        // All authenticated users
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
