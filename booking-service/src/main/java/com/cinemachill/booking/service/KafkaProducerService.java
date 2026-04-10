package com.cinemachill.booking.service;

import com.cinemachill.common.dto.BookingResponse;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, BookingResponse> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, BookingResponse> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendBookingConfirmed(BookingResponse booking) {
        kafkaTemplate.send("booking.confirmed", booking.getBookingId(), booking);
    }

    public void sendBookingCancelled(String bookingId) {
        kafkaTemplate.send("booking.cancelled", bookingId, null);
    }
}