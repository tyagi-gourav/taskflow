
// src/main/java/com/taskflow/auth_service/config/SecurityConfig.java
package com.taskflow.auth_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable()) // we’re not using Spring’s login yet
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth",              // if controller maps GET /auth
                                "/auth/home",         // if controller maps GET /auth/home
                                "/css/**", "/js/**", "/images/**", "/public/**",
                                "/error", "/health"
                        ).permitAll()
                        .anyRequest().permitAll() // allow everything for now while building
                );

        // IMPORTANT: Do NOT add JwtFilter yet.
        // We'll enable it later using:
        // .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

        return http.build();
    }
}
