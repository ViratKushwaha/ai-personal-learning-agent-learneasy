package com.kaggle.capstone.controller;

import com.kaggle.capstone.config.JwtTokenProvider;
import com.kaggle.capstone.model.User;
import com.kaggle.capstone.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public UserController(UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Get current user data from session (requires valid token in cookie or Authorization header)
     */
    @GetMapping("profile")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        try {
            // Try Authorization header first
            String authHeader = request.getHeader("Authorization");
            String token = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            } else if (request.getCookies() != null) {
                // Fall back to cookie named 'token'
                for (jakarta.servlet.http.Cookie c : request.getCookies()) {
                    if ("token".equals(c.getName())) {
                        token = c.getValue();
                        break;
                    }
                }
            }

            if (token == null) {
                return ResponseEntity.status(401).body(java.util.Map.of("message", "No token provided"));
            }

            // Validate token
            if (!jwtTokenProvider.validateToken(token)) {
                return ResponseEntity.status(401).body(java.util.Map.of("message", "Token is invalid or expired"));
            }

            // Get user ID from token
            String userId = jwtTokenProvider.getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(java.util.Map.of("message", "Cannot extract user ID from token"));
            }

            // Fetch user from database
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.status(404).body(java.util.Map.of("message", "User not found"));
            }

            // Return user data (without password)
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("fullName", user.getFullName());
            response.put("createdAt", user.getCreatedAt());
            response.put("updatedAt", user.getUpdatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("message", "Error retrieving user: " + e.getMessage()));
        }
    }
}
