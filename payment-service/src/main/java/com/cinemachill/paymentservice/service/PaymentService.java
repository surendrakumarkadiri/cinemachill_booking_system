package com.cinemachill.paymentservice.service;

import com.cinemachill.common.dto.PaymentRequest;
import com.cinemachill.common.dto.PaymentResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

    private final KafkaProducerService kafkaProducerService;

    public PaymentService(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        String paymentId = UUID.randomUUID().toString();
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Simulate payment processing (90% success rate for demo)
        boolean success = ThreadLocalRandom.current().nextInt(100) < 90;

        PaymentResponse response = new PaymentResponse(
            paymentId,
            request.getBookingId(),
            request.getAmount(),
            success ? "success" : "failed",
            transactionId
        );

        if (success) {
            response.setMessage("Payment processed successfully");
            kafkaProducerService.sendPaymentSuccess(response);
        } else {
            response.setMessage("Payment failed due to insufficient funds");
            kafkaProducerService.sendPaymentFailed(response);
        }

        return response;
    }
}