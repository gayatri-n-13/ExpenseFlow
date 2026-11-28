package com.example.demo.controller;

import com.example.demo.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.http.HttpHeaders;
import com.example.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email != null && !email.isBlank() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return ResponseEntity.badRequest().body("A valid email address is required");
            }
            var user = email == null || email.isBlank()
                    ? authService.register(body.get("username"), body.get("password"))
                    : authService.register(body.get("username"), body.get("password"), email.trim());
            return ResponseEntity.ok(Map.of("userId", user.getUserId(), "username", user.getUsername()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String token = authService.login(username, body.get("password"));
            return ResponseEntity.ok(Map.of("token", token, "userId", authService.getUserId(username), "username", username));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    // The gateway currently permits /auth/** for login and registration. Validate the JWT
    // here as well before revealing the authenticated user's registered email.
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> profile(@PathVariable Long userId,
                                     @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing bearer token");
            }
            String username = authServiceJwtUsername(authorization.substring(7));
            var user = authService.getUserById(userId);
            if (!user.getUsername().equals(username)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cannot access another user's profile");
            }
            return ResponseEntity.ok(Map.of("userId", user.getUserId(), "username", user.getUsername(),
                    "email", user.getEmail() == null ? "" : user.getEmail()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateProfile(@PathVariable Long userId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody Map<String, String> body) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing bearer token");
        }
        String email = body.get("email");
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ResponseEntity.badRequest().body("A valid email address is required");
        }
        String username;
        try { username = authServiceJwtUsername(authorization.substring(7)); }
        catch (Exception e) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token"); }
        var account = authService.getUserById(userId);
        if (!account.getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cannot update another user's profile");
        }
        try {
            var user = authService.updateEmail(userId, email.trim());
            return ResponseEntity.ok(Map.of("userId", user.getUserId(), "username", user.getUsername(), "email", user.getEmail()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Email address is already in use");
        }
    }

    private String authServiceJwtUsername(String token) {
        return jwtUtil.extractUsername(token);
    }
}
