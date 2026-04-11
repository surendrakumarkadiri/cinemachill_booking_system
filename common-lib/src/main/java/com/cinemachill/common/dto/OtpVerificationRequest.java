package com.cinemachill.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OtpVerificationRequest {
    @NotNull
    @Email
    private String email;

    @NotNull
    @Size(min = 6, max = 6)
    private String otp;

    @NotNull
    private String purpose;

    // Constructors
    public OtpVerificationRequest() {}

    public OtpVerificationRequest(String email, String otp, String purpose) {
        this.email = email;
        this.otp = otp;
        this.purpose = purpose;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}