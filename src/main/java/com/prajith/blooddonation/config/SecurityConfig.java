package com.prajith.blooddonation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Temporary security configuration:
 *  - disables CSRF (for simplicity while using Postman)
 *  - allows all requests without authentication
 *
 * Later, you can replace this with real auth (JWT, etc.).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // disable CSRF for APIs tested via Postman
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // allow ALL requests without auth
                );
        return http.build();
    }
}
