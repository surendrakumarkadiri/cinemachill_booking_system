package com.cinemachill.notificationservice.controller;

import com.cinemachill.common.dto.OtpRequest;
import com.cinemachill.common.dto.OtpResponse;
import com.cinemachill.common.dto.OtpVerificationRequest;
import com.cinemachill.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "notification-service running");
    }

    @PostMapping("/otp/send")
    public ResponseEntity<OtpResponse> sendOtp(@Valid @RequestBody OtpRequest request) {
        OtpResponse response = notificationService.sendOtp(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<OtpResponse> verifyOtp(@Valid @RequestBody OtpVerificationRequest request) {
        OtpResponse response = notificationService.verifyOtp(request);
        return ResponseEntity.ok(response);
    }
}
