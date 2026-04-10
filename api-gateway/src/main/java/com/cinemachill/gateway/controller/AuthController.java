package com.cinemachill.gateway.controller;

import com.cinemachill.gateway.dto.AuthRequest;
import com.cinemachill.gateway.dto.AuthResponse;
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
    public Mono<ResponseEntity<AuthResponse>> login(@RequestBody AuthRequest request) {
        return authService.authenticate(request)
                .map(token -> ResponseEntity.ok(new AuthResponse(token)))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<AuthResponse>> register(@RequestBody AuthRequest request) {
        return authService.register(request)
                .map(token -> ResponseEntity.ok(new AuthResponse(token)))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    @PostMapping("/validate")
    public Mono<ResponseEntity<Void>> validate(@RequestHeader("Authorization") String token) {
        return authService.validateToken(token)
                .flatMap(valid -> valid ? Mono.just(ResponseEntity.ok().build())
                                      : Mono.just(ResponseEntity.badRequest().build()));
    }
}