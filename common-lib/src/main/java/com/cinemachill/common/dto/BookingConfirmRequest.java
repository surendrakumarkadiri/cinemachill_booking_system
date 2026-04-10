package com.cinemachill.common.dto;

import jakarta.validation.constraints.NotBlank;

public class BookingConfirmRequest {

    @NotBlank
    private String holdId;

    @NotBlank
    private String paymentMethodId;

    @NotBlank
    private String idempotencyKey;

    public String getHoldId() {
        return holdId;
    }

    public void setHoldId(String holdId) {
        this.holdId = holdId;
    }

    public String getPaymentMethodId() {
        return paymentMethodId;
    }

    public void setPaymentMethodId(String paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}
