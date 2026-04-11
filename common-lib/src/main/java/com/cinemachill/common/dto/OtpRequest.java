package com.cinemachill.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class OtpRequest {
    @NotNull
    @Email
    private String email;

    @NotNull
    private String purpose; // "registration", "password_reset", "booking_verification", etc.

    // Constructors
    public OtpRequest() {}

    public OtpRequest(String email, String purpose) {
        this.email = email;
        this.purpose = purpose;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}