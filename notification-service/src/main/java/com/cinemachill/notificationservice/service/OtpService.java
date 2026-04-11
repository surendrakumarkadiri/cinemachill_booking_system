package com.cinemachill.notificationservice.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OtpService {

    private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();

    public String generateOtp(String email, String purpose) {
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        String key = email + ":" + purpose;
        otpStore.put(key, new OtpData(otp, LocalDateTime.now().plusMinutes(5)));
        return otp;
    }

    public boolean validateOtp(String email, String purpose, String otp) {
        String key = email + ":" + purpose;
        OtpData otpData = otpStore.get(key);

        if (otpData == null) {
            return false;
        }

        if (otpData.expiresAt.isBefore(LocalDateTime.now())) {
            otpStore.remove(key);
            return false;
        }

        boolean isValid = otpData.otp.equals(otp);
        if (isValid) {
            otpStore.remove(key); // One-time use
        }
        return isValid;
    }

    private static class OtpData {
        String otp;
        LocalDateTime expiresAt;

        OtpData(String otp, LocalDateTime expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }
    }
}