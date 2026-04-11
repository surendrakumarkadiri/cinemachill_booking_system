package com.cinemachill.common.dto;

import java.time.LocalDateTime;

public class PaymentResponse {
    private String paymentId;
    private String bookingId;
    private Double amount;
    private String status; // "success", "failed", "pending"
    private String transactionId;
    private LocalDateTime timestamp;
    private String message;

    // Constructors
    public PaymentResponse() {}

    public PaymentResponse(String paymentId, String bookingId, Double amount, String status, String transactionId) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.status = status;
        this.transactionId = transactionId;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}