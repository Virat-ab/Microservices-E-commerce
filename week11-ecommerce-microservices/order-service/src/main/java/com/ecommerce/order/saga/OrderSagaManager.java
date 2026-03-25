package com.ecommerce.order.saga;

import com.ecommerce.common.events.*;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSagaManager {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public void startOrderSaga(Order order) {
        log.info("Starting order saga for order: {}", order.getId());

        // Step 1: Publish OrderCreated — triggers Inventory reservation
        Map<String, Object> event = Map.of(
            "eventType", "OrderCreated",
            "orderId", order.getId().toString(),
            "customerId", order.getCustomerId().toString(),
            "totalAmount", order.getTotalAmount(),
            "timestamp", Instant.now().toString()
        );
        kafkaTemplate.send("order-events", order.getId().toString(), event);
        log.info("Published OrderCreated event for order: {}", order.getId());
    }

    @KafkaListener(topics = "inventory-events", groupId = "order-saga-group")
    @Transactional
    public void handleInventoryEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String orderId = (String) event.get("orderId");

        if ("InventoryReserved".equals(eventType)) {
            log.info("Inventory reserved for order: {}", orderId);
            Order order = findOrder(orderId);
            order.setStatus(OrderStatus.INVENTORY_RESERVED);
            orderRepository.save(order);

            // Step 2: Trigger payment processing
            kafkaTemplate.send("payment-events", orderId, Map.of(
                "eventType", "PaymentRequested",
                "orderId", orderId,
                "customerId", order.getCustomerId().toString(),
                "amount", order.getTotalAmount(),
                "timestamp", Instant.now().toString()
            ));

        } else if ("InventoryReservationFailed".equals(eventType)) {
            log.warn("Inventory reservation failed for order: {}", orderId);
            cancelOrder(orderId, "Inventory unavailable: " + event.get("reason"));
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "order-saga-group")
    @Transactional
    public void handlePaymentEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String orderId = (String) event.get("orderId");

        if ("PaymentCompleted".equals(eventType)) {
            log.info("Payment completed for order: {}", orderId);
            Order order = findOrder(orderId);
            order.setStatus(OrderStatus.CONFIRMED);
            order.setPaymentId((String) event.get("paymentId"));
            order.setConfirmedAt(Instant.now());
            orderRepository.save(order);

            kafkaTemplate.send("order-events", orderId, Map.of(
                "eventType", "OrderConfirmed",
                "orderId", orderId,
                "customerId", order.getCustomerId().toString(),
                "confirmedAt", order.getConfirmedAt().toString()
            ));
            log.info("Order {} confirmed successfully", orderId);

        } else if ("PaymentFailed".equals(eventType)) {
            log.warn("Payment failed for order: {}, reason: {}", orderId, event.get("reason"));
            cancelOrder(orderId, "Payment failed: " + event.get("reason"));
        }
    }

    @Transactional
    public void cancelOrder(String orderId, String reason) {
        Order order = findOrder(orderId);
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancellationReason(reason);
        order.setCancelledAt(Instant.now());
        orderRepository.save(order);

        // Compensating: release inventory
        kafkaTemplate.send("inventory-events", orderId, Map.of(
            "eventType", "ReleaseInventory",
            "orderId", orderId,
            "reason", reason
        ));

        // Compensating: refund if payment was made
        if (order.getPaymentId() != null) {
            kafkaTemplate.send("payment-events", orderId, Map.of(
                "eventType", "RefundRequested",
                "orderId", orderId,
                "paymentId", order.getPaymentId(),
                "amount", order.getTotalAmount()
            ));
        }

        kafkaTemplate.send("order-events", orderId, Map.of(
            "eventType", "OrderCancelled",
            "orderId", orderId,
            "reason", reason,
            "cancelledAt", order.getCancelledAt().toString()
        ));
        log.info("Order {} cancelled: {}", orderId, reason);
    }

    private Order findOrder(String orderId) {
        return orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }
}
