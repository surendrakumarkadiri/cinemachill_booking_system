package com.cinemachill.paymentservice.service;

import com.cinemachill.common.dto.PaymentResponse;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, PaymentResponse> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, PaymentResponse> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentSuccess(PaymentResponse payment) {
        kafkaTemplate.send("payment.success", payment.getPaymentId(), payment);
    }

    public void sendPaymentFailed(PaymentResponse payment) {
        kafkaTemplate.send("payment.failed", payment.getPaymentId(), payment);
    }
}