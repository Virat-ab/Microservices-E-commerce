package com.ecommerce.inventory.service;

import com.ecommerce.inventory.model.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-events", groupId = "inventory-service-group")
    @Transactional
    public void handleOrderEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String orderId = (String) event.get("orderId");

        if ("OrderCreated".equals(eventType)) {
            // In a real system, items would be in the event payload
            // Simulate successful reservation
            log.info("Reserving inventory for order: {}", orderId);
            kafkaTemplate.send("inventory-events", orderId, Map.of(
                "eventType", "InventoryReserved",
                "orderId", orderId,
                "reservationId", UUID.randomUUID().toString()
            ));
        } else if ("ReleaseInventory".equals(eventType)) {
            log.info("Releasing inventory for order: {}", orderId);
        }
    }

    @Transactional
    public InventoryItem updateStock(UUID productId, int quantity) {
        InventoryItem item = inventoryRepository.findByProductId(productId)
            .orElse(InventoryItem.builder()
                .productId(productId)
                .availableQuantity(0)
                .reservedQuantity(0)
                .reorderThreshold(10)
                .build());
        item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
        InventoryItem saved = inventoryRepository.save(item);
        if (saved.getAvailableQuantity() <= saved.getReorderThreshold()) {
            kafkaTemplate.send("inventory-events", productId.toString(), Map.of(
                "eventType", "LowStockWarning",
                "productId", productId.toString(),
                "currentStock", saved.getAvailableQuantity()
            ));
        }
        return saved;
    }

    public List<InventoryItem> getLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }
}
