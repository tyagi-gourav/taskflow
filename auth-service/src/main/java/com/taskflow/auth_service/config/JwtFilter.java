
// src/main/java/com/taskflow/auth_service/config/JwtFilter.java
package com.taskflow.auth_service.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String secret;

    /**
     * Skip filtering for public routes while you are building:
     * - /auth (your login/home page)
     * - static assets
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/auth")
                || path.startsWith("/css")
                || path.startsWith("/js")
                || path.startsWith("/images")
                || path.startsWith("/public")
                || path.equals("/error")
                || path.startsWith("/health")
                || path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = extractJwtFromCookies(request.getCookies());

        if (token != null) {
            try {
                Algorithm algorithm = Algorithm.HMAC256(secret);
                JWTVerifier verifier = JWT.require(algorithm)
                        .withIssuer("taskflow")
                        .build();

                DecodedJWT decodedJWT = verifier.verify(token);

                // You can attach info to request if needed
                request.setAttribute("name", decodedJWT.getSubject());

                // NOTE: We're not setting SecurityContext here
                // because you are not enforcing auth yet.
            } catch (Exception e) {
                // Invalid token → do not redirect. Just proceed.
                // You will enforce 401/redirect later via AuthenticationEntryPoint.
            }
        }
        // No token → do nothing. Let request flow.
        filterChain.doFilter(request, response);
    }

    private String extractJwtFromCookies(Cookie[] cookies) {
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if ("jwt".equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}
