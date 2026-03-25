package com.ecommerce.inventory.model;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity @Table(name = "inventory_items")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class InventoryItem {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, unique = true) private UUID productId;
    @Column(nullable = false) private Integer availableQuantity;
    @Column(nullable = false) private Integer reservedQuantity;
    @Column(nullable = false) private Integer reorderThreshold;
    @Version private Long version;
}
