package com.cinemachill.notificationservice.service;

import com.cinemachill.common.dto.BookingResponse;
import com.cinemachill.common.dto.OtpRequest;
import com.cinemachill.common.dto.OtpResponse;
import com.cinemachill.common.dto.OtpVerificationRequest;
import com.cinemachill.common.dto.PaymentResponse;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final OtpService otpService;

    public NotificationService(JavaMailSender mailSender, OtpService otpService) {
        this.mailSender = mailSender;
        this.otpService = otpService;
    }

    @KafkaListener(topics = "booking.confirmed", groupId = "notification-service")
    public void handleBookingConfirmed(BookingResponse booking) {
        sendEmail(booking.getUserId() + "@example.com", "Booking Confirmed",
                "Your booking " + booking.getBookingId() + " has been confirmed. Total: $" + booking.getTotalAmount());
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "notification-service")
    public void handleBookingCancelled(String bookingId) {
        sendEmail("user@example.com", "Booking Cancelled", "Your booking " + bookingId + " has been cancelled.");
    }

    @KafkaListener(topics = "payment.success", groupId = "notification-service")
    public void handlePaymentSuccess(PaymentResponse payment) {
        sendEmail("user@example.com", "Payment Successful",
                "Payment of $" + payment.getAmount() + " for booking " + payment.getBookingId() + " was successful. Transaction ID: " + payment.getTransactionId());
    }

    @KafkaListener(topics = "payment.failed", groupId = "notification-service")
    public void handlePaymentFailed(PaymentResponse payment) {
        sendEmail("user@example.com", "Payment Failed",
                "Payment of $" + payment.getAmount() + " for booking " + payment.getBookingId() + " failed. Reason: " + payment.getMessage());
    }

    public OtpResponse sendOtp(OtpRequest request) {
        String otp = otpService.generateOtp(request.getEmail(), request.getPurpose());
        sendEmail(request.getEmail(), "Your OTP Code",
                "Your OTP for " + request.getPurpose() + " is: " + otp + ". This code expires in 5 minutes.");
        return new OtpResponse(request.getEmail(), request.getPurpose(), true, "OTP sent successfully");
    }

    public OtpResponse verifyOtp(OtpVerificationRequest request) {
        boolean isValid = otpService.validateOtp(request.getEmail(), request.getPurpose(), request.getOtp());
        if (isValid) {
            return new OtpResponse(request.getEmail(), request.getPurpose(), true, "OTP verified successfully");
        } else {
            return new OtpResponse(request.getEmail(), request.getPurpose(), false, "Invalid or expired OTP");
        }
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}