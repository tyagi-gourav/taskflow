
package com.taskflow.auth_service.controller;

import com.taskflow.auth_service.entity.User;
import com.taskflow.auth_service.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping   // <-- now /auth
    public String showAuthPage(@RequestParam(value = "error", required = false) String error,
                               Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }
        return "auth";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam("username") String name,
                              @RequestParam("password") String password,
                              Model model,
                              HttpServletResponse response) {
        User user = authService.getUserDetails(name);
        model.addAttribute("user",user);
        try {
            String jwt = authService.validateUser(name, password);
            System.out.println("Generated JWT: " + jwt);
            if (jwt == null || jwt.isBlank()) {
                model.addAttribute("error", "Invalid username or password");
                return "auth";
            }
            Cookie cookie = new Cookie("jwt", jwt);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            // cookie.setSecure(true); // enable on HTTPS
            cookie.setMaxAge(60 * 60);
            response.addCookie(cookie);
           // model.addAttribute("user", user); // if you already have the User object
            return "login"; // or wherever you want to land
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth";
        }
    }

    @PostMapping("/signup")
    public String handleSignup(@ModelAttribute User user, Model model) {
        try {
            authService.saveUser(user);
            model.addAttribute("message", "Signup successful. Please log in.");
        } catch (Exception e) {
            model.addAttribute("error", "Signup failed: " + e.getMessage());
        }
        return "auth";
    }
}