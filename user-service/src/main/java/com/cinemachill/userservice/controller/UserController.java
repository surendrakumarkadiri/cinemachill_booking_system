package com.cinemachill.userservice.controller;

import com.cinemachill.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "user-service running");
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }

        Optional<String> userId = userService.authenticate(username, password);
        if (userId.isPresent()) {
            return ResponseEntity.ok(Map.of("userId", userId.get()));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> userData) {
        String username = userData.get("username");
        String password = userData.get("password");
        String email = userData.get("email");
        String phone = userData.get("phone");

        if (username == null || password == null || email == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username, password, and email are required"));
        }

        Optional<String> userId = userService.register(username, password, email, phone);
        if (userId.isPresent()) {
            return ResponseEntity.ok(Map.of("userId", userId.get(), "message", "User registered successfully"));
        } else {
            return ResponseEntity.status(409).body(Map.of("error", "Username or email already exists"));
        }
    }
}
