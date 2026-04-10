package com.cinemachill.notificationservice.service;

import com.cinemachill.common.dto.BookingResponse;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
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

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}