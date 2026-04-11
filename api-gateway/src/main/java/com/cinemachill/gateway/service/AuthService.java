package com.cinemachill.gateway.service;

import com.cinemachill.gateway.dto.AuthRequest;
import com.cinemachill.gateway.exception.UserServiceUnavailableException;
import com.cinemachill.gateway.util.JwtUtil;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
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
    private final CircuitBreaker userServiceCircuitBreaker;

    public AuthService(WebClient.Builder webClientBuilder,
                       JwtUtil jwtUtil,
                       CircuitBreaker userServiceCircuitBreaker,
                       @Value("${user-service.url:http://localhost:8081}") String userServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(userServiceUrl).build();
        this.jwtUtil = jwtUtil;
        this.userServiceCircuitBreaker = userServiceCircuitBreaker;
    }

    public Mono<String> authenticate(AuthRequest request) {
        return withCircuitBreaker(webClient.post()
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
                }));
    }

    public Mono<String> register(AuthRequest request) {
        return withCircuitBreaker(webClient.post()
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
                }));
    }

    private <T> Mono<T> withCircuitBreaker(Mono<T> upstream) {
        return upstream
                .transformDeferred(CircuitBreakerOperator.of(userServiceCircuitBreaker))
                .onErrorMap(throwable -> new UserServiceUnavailableException("User service unavailable", throwable));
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