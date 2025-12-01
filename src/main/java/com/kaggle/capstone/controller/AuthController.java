package com.kaggle.capstone.controller;

import com.kaggle.capstone.config.JwtTokenProvider;
import com.kaggle.capstone.dto.UserSignupPayload;
import com.kaggle.capstone.model.User;
import com.kaggle.capstone.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody UserSignupPayload payload) {
        try {
            User user = userService.registerUser(
                payload.getEmail(),
                payload.getPassword(),
                payload.getFullName()
            );

            return ResponseEntity.status(201).build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        try {
            User user = userService.loginUser(
                payload.get("email"),
                payload.get("password")
            );
            
            // Generate JWT token
            String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
            
            // Set token as HttpOnly cookie
            long maxAgeSeconds = jwtTokenProvider.getExpirationMs() / 1000;
            ResponseCookie cookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(false) // set to true in production
                    .path("/")
                    .maxAge(maxAgeSeconds)
                    .sameSite("Lax")
                    .build();

            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("fullName", user.getFullName());
            response.put("createdAt", user.getCreatedAt());
            response.put("updatedAt", user.getUpdatedAt());

            System.out.println(cookie.toString());
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(HttpServletRequest request) {
        try {
            // Try Authorization header first
            String authHeader = request.getHeader("Authorization");
            String token = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            } else if (request.getCookies() != null) {
                // fall back to cookie named 'token'
                for (jakarta.servlet.http.Cookie c : request.getCookies()) {
                    if ("token".equals(c.getName())) {
                        token = c.getValue();
                        break;
                    }
                }
            }

            if (token == null) {
                return ResponseEntity.status(401).body(Map.of("message", "No token provided"));
            }

            if (jwtTokenProvider.validateToken(token)) {
                String userId = jwtTokenProvider.getUserIdFromToken(token);
                return ResponseEntity.ok(Map.of("userId", userId, "valid", true));
            } else {
                return ResponseEntity.status(401).body(Map.of("message", "Token is invalid or expired"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", "Token validation failed"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // Clear the token cookie
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("message", "Logged out"));
    }
}
