package com.ecommerce.payment.service;

import com.ecommerce.payment.model.Payment;
import com.ecommerce.payment.model.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "payment-events", groupId = "payment-service-group")
    @Transactional
    public void handlePaymentEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String orderId = (String) event.get("orderId");

        if ("PaymentRequested".equals(eventType)) {
            processPayment(orderId, event);
        } else if ("RefundRequested".equals(eventType)) {
            processRefund(orderId, (String) event.get("paymentId"),
                new BigDecimal(event.get("amount").toString()));
        }
    }

    private void processPayment(String orderId, Map<String, Object> event) {
        log.info("Processing payment for order: {}", orderId);

        Payment payment = Payment.builder()
            .orderId(UUID.fromString(orderId))
            .customerId(UUID.fromString((String) event.get("customerId")))
            .amount(new BigDecimal(event.get("amount").toString()))
            .currency("USD")
            .paymentMethod("CARD")
            .status(PaymentStatus.PROCESSING)
            .build();

        Payment saved = paymentRepository.save(payment);

        // Simulate payment gateway call
        boolean success = simulateGateway(saved.getAmount());

        if (success) {
            saved.setStatus(PaymentStatus.COMPLETED);
            saved.setTransactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            saved.setProcessedAt(Instant.now());
            paymentRepository.save(saved);

            kafkaTemplate.send("payment-events", orderId, Map.of(
                "eventType", "PaymentCompleted",
                "orderId", orderId,
                "paymentId", saved.getId().toString(),
                "amount", saved.getAmount(),
                "transactionRef", saved.getTransactionRef()
            ));
            log.info("Payment completed for order: {}", orderId);
        } else {
            saved.setStatus(PaymentStatus.FAILED);
            saved.setFailureReason("Gateway declined");
            paymentRepository.save(saved);

            kafkaTemplate.send("payment-events", orderId, Map.of(
                "eventType", "PaymentFailed",
                "orderId", orderId,
                "reason", "Gateway declined"
            ));
            log.warn("Payment failed for order: {}", orderId);
        }
    }

    private void processRefund(String orderId, String paymentId, BigDecimal amount) {
        if (paymentId == null) return;
        paymentRepository.findById(UUID.fromString(paymentId)).ifPresent(p -> {
            p.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(p);
            log.info("Payment {} refunded for order: {}", paymentId, orderId);
        });
    }

    private boolean simulateGateway(BigDecimal amount) {
        // Simulate 95% success rate
        return Math.random() > 0.05;
    }
}
