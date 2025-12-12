package com.taskflow.auth_service.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.taskflow.auth_service.entity.User;
import com.taskflow.auth_service.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    AuthRepository authRepository;


    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationTime;
    // 1 hour


    public String validateUser(String name, String password) {
        User user = authRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("User not found"));
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        Algorithm algorithm = Algorithm.HMAC256(secret);

        return JWT.create()
                .withIssuer("taskflow")
                .withSubject(name)
                .withClaim("email", user.getEmail())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + expirationTime))
                .sign(algorithm);

    }

    public void saveUser(User user) {
        String rawPass=user.getPassword();
        String encodedPassword = new BCryptPasswordEncoder().encode(rawPass);
        user.setPassword(encodedPassword);
        user.setRole("USER");
        user.setCreatedAt(LocalDate.now());
        authRepository.save(user);
    }

    public User getUserDetails(String name) {
        return authRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
