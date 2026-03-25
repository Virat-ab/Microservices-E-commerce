package com.ecommerce.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    @KafkaListener(topics = "order-events", groupId = "notification-service-group")
    public void handleOrderEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String orderId = (String) event.get("orderId");

        switch (eventType != null ? eventType : "") {
            case "OrderCreated" -> {
                log.info("Sending order confirmation for order: {}", orderId);
                sendNotification("Order Confirmation",
                    "Your order " + orderId + " has been received and is being processed.");
            }
            case "OrderConfirmed" -> {
                log.info("Sending order confirmed notification for order: {}", orderId);
                sendNotification("Order Confirmed",
                    "Great news! Your order " + orderId + " has been confirmed.");
            }
            case "OrderCancelled" -> {
                log.info("Sending order cancelled notification for order: {}", orderId);
                sendNotification("Order Cancelled",
                    "Your order " + orderId + " has been cancelled. Reason: " + event.get("reason"));
            }
            default -> log.debug("Unhandled order event type: {}", eventType);
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-service-group")
    public void handlePaymentEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        if ("PaymentCompleted".equals(eventType)) {
            log.info("Sending payment receipt for order: {}", event.get("orderId"));
            sendNotification("Payment Receipt",
                "Payment of " + event.get("amount") + " received. Transaction: " + event.get("transactionRef"));
        } else if ("PaymentFailed".equals(eventType)) {
            sendNotification("Payment Failed",
                "Payment for order " + event.get("orderId") + " failed. Reason: " + event.get("reason"));
        }
    }

    @KafkaListener(topics = "inventory-events", groupId = "notification-service-group")
    public void handleInventoryEvent(Map<String, Object> event) {
        if ("LowStockWarning".equals(event.get("eventType"))) {
            log.warn("Low stock warning for product: {}, current: {}",
                event.get("productId"), event.get("currentStock"));
            sendNotification("Low Stock Alert",
                "Product " + event.get("productId") + " is running low. Current stock: " + event.get("currentStock"));
        }
    }

    private void sendNotification(String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("notifications@ecommerce.com");
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Notification sent: {}", subject);
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
        }
    }
}
