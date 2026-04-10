package com.cinemachill.gateway.service;

import com.cinemachill.gateway.dto.AuthRequest;
import com.cinemachill.gateway.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class AuthService {

    private final WebClient webClient;
    private final JwtUtil jwtUtil;

    @Value("${user-service.url:http://localhost:8081}")
    private String userServiceUrl;

    public AuthService(WebClient.Builder webClientBuilder, JwtUtil jwtUtil) {
        this.webClient = webClientBuilder.baseUrl(userServiceUrl).build();
        this.jwtUtil = jwtUtil;
    }

    public Mono<String> authenticate(AuthRequest request) {
        return webClient.post()
                .uri("/api/users/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(response -> {
                    if (response.containsKey("userId")) {
                        String userId = (String) response.get("userId");
                        return Mono.just(jwtUtil.generateToken(userId));
                    } else {
                        return Mono.error(new RuntimeException("Authentication failed"));
                    }
                });
    }

    public Mono<String> register(AuthRequest request) {
        return webClient.post()
                .uri("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(response -> {
                    if (response.containsKey("userId")) {
                        String userId = (String) response.get("userId");
                        return Mono.just(jwtUtil.generateToken(userId));
                    } else {
                        return Mono.error(new RuntimeException("Registration failed"));
                    }
                });
    }

    public Mono<Boolean> validateToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return Mono.just(false);
        }
        String jwtToken = token.substring(7);
        try {
            String userId = jwtUtil.extractUserId(jwtToken);
            return Mono.just(jwtUtil.validateToken(jwtToken, userId));
        } catch (Exception e) {
            return Mono.just(false);
        }
    }
}