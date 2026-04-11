package com.cinemachill.gateway.controller;

import com.cinemachill.common.dto.ErrorResponse;
import com.cinemachill.gateway.dto.AuthRequest;
import com.cinemachill.gateway.dto.AuthResponse;
import com.cinemachill.gateway.exception.UserServiceUnavailableException;
import com.cinemachill.gateway.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<Object>> login(@RequestBody AuthRequest request) {
        return authService.authenticate(request)
                .map(token -> ResponseEntity.<Object>ok(new AuthResponse(token)))
                .onErrorResume(UserServiceUnavailableException.class,
                        ex -> Mono.just(ResponseEntity.status(503).body(
                                new ErrorResponse(503, "Service Unavailable", "User service unavailable", "/api/auth/login"))))
                .onErrorResume(ex -> true,
                        ex -> Mono.just(ResponseEntity.status(401).body(
                                new ErrorResponse(401, "Unauthorized", "Authentication failed", "/api/auth/login"))));
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<Object>> register(@RequestBody AuthRequest request) {
        return authService.register(request)
                .map(token -> ResponseEntity.<Object>ok(new AuthResponse(token)))
                .onErrorResume(UserServiceUnavailableException.class,
                        ex -> Mono.just(ResponseEntity.status(503).body(
                                new ErrorResponse(503, "Service Unavailable", "User service unavailable", "/api/auth/register"))))
                .onErrorResume(ex -> true,
                        ex -> Mono.just(ResponseEntity.status(400).body(
                                new ErrorResponse(400, "Bad Request", "Registration failed", "/api/auth/register"))));
    }

    @PostMapping("/validate")
    public Mono<ResponseEntity<Void>> validate(@RequestHeader("Authorization") String token) {
        return authService.validateToken(token)
                .flatMap(valid -> valid ? Mono.just(ResponseEntity.ok().build())
                                      : Mono.just(ResponseEntity.badRequest().build()));
    }
}