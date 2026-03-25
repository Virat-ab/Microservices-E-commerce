package com.ecommerce.inventory.repository;
import com.ecommerce.inventory.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<InventoryItem, UUID> {
    Optional<InventoryItem> findByProductId(UUID productId);
    @Query("SELECT i FROM InventoryItem i WHERE i.availableQuantity <= i.reorderThreshold")
    List<InventoryItem> findLowStockItems();
}
