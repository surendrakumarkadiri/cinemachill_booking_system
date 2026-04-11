package com.cinemachill.common.dto;

import java.time.LocalDateTime;

public class OtpResponse {
    private String email;
    private String purpose;
    private boolean success;
    private String message;
    private LocalDateTime expiresAt;

    // Constructors
    public OtpResponse() {}

    public OtpResponse(String email, String purpose, boolean success, String message) {
        this.email = email;
        this.purpose = purpose;
        this.success = success;
        this.message = message;
        this.expiresAt = LocalDateTime.now().plusMinutes(5); // 5 minutes expiry
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}